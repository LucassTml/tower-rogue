# Installs a staged update once the game has closed (Windows). Started by the game, which passes
# TC_PID, TC_TARGET, TC_RUN and TC_ARGS as environment variables so that no path needs quoting.
# New files are in <target>\.update\new; the old ones end up in <target>\previous-version.
# Keep this file plain ASCII (Windows PowerShell 5 reads it in the system code page) and free of
# cmdlets (they fail to load when the game was started from PowerShell 7).
$ErrorActionPreference = 'Stop'

$target = $env:TC_TARGET
$work = [IO.Path]::Combine($target, '.update')
$fresh = [IO.Path]::Combine($work, 'new')
$old = [IO.Path]::Combine($work, 'old')
$previous = [IO.Path]::Combine($target, 'previous-version')

function Test-There([string]$path) {
    return [IO.File]::Exists($path) -or [IO.Directory]::Exists($path)
}

# Files of a program that just closed, or that a virus scanner is reading, stay locked for a moment.
function Move-Entry([string]$from, [string]$to) {
    for ($try = 1; $true; $try++) {
        try {
            if ([IO.Directory]::Exists($from)) { [IO.Directory]::Move($from, $to) }
            else { [IO.File]::Move($from, $to) }
            return
        } catch {
            if ($try -ge 40) { throw }
            [Threading.Thread]::Sleep(500)
        }
    }
}

$added = [Collections.ArrayList]::new()
$kept = [Collections.ArrayList]::new()
$result = 'failed'
try {
    $game = $null
    try { $game = [Diagnostics.Process]::GetProcessById([int]$env:TC_PID) } catch { } # closed already
    if ($game -and -not $game.WaitForExit(60000)) { throw 'the game is still running' }
    if ([IO.Directory]::Exists($old)) { [IO.Directory]::Delete($old, $true) }
    [void][IO.Directory]::CreateDirectory($old)
    foreach ($item in [IO.Directory]::GetFileSystemEntries($fresh)) {
        $name = [IO.Path]::GetFileName($item)
        $place = [IO.Path]::Combine($target, $name)
        if (Test-There $place) {
            Move-Entry $place ([IO.Path]::Combine($old, $name))
            [void]$kept.Add($name)
        }
        Move-Entry $item $place
        [void]$added.Add($name)
    }
    $result = 'ok'
} catch {
    "putting the previous version back: $_"
    foreach ($name in $added) {
        try { Move-Entry ([IO.Path]::Combine($target, $name)) ([IO.Path]::Combine($fresh, $name)) }
        catch { "could not remove ${name}: $_" }
    }
    foreach ($name in $kept) {
        try { Move-Entry ([IO.Path]::Combine($old, $name)) ([IO.Path]::Combine($target, $name)) }
        catch { "could not restore ${name}: $_" }
    }
}
if ($result -eq 'ok') {
    try {
        if ([IO.Directory]::Exists($previous)) { [IO.Directory]::Delete($previous, $true) }
        Move-Entry $old $previous
    } catch { "could not keep the previous version: $_" }
}
[IO.File]::WriteAllText([IO.Path]::Combine($work, 'result'), $result)

if ($env:TC_RUN) {
    $start = [Diagnostics.ProcessStartInfo]::new()
    $start.FileName = $env:TC_RUN
    $start.Arguments = [string]$env:TC_ARGS
    $start.WorkingDirectory = $target
    $start.UseShellExecute = $true
    foreach ($name in 'TC_PID', 'TC_TARGET', 'TC_RUN', 'TC_ARGS') { [Environment]::SetEnvironmentVariable($name, $null) }
    [void][Diagnostics.Process]::Start($start)
}

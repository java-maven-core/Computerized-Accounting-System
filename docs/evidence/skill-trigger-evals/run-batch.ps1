# Runs trigger evals for (skill, eval-set) pairs one at a time with 2 workers.
# Stops the whole batch as soon as one skill reports errored runs (e.g. usage limit),
# so later skills are not burned as errored runs.
$ErrorActionPreference = 'Continue'
$env:Path = [Environment]::GetEnvironmentVariable('Path','Machine') + ';' + [Environment]::GetEnvironmentVariable('Path','User')
$env:PYTHONUTF8 = '1'
$W = 'C:\Users\User\AppData\Local\Temp\claude\8019884e0f924205\82f9f430-4693-42c2-9023-983e3eef1296\scratchpad\skill-evals'
$env:PYTHONPATH = $W
$jobs = @(
  
  
  @{ skill = 'cas-database-data';     set = 'evals-cas-database-data-rerun.json';    tag = 'cas-database-data-rerun' },
  @{ skill = 'cas-testing-tdd';       set = 'evals-cas-testing-tdd.json';            tag = 'cas-testing-tdd' }
)
foreach ($j in $jobs) {
    $t = Get-Date
    Set-Location "$W\root-$($j.skill)"
    python -m scripts.run_eval --eval-set "$W\$($j.set)" `
        --skill-path "D:\Computerized Accounting System\.claude\skills\$($j.skill)" `
        --runs-per-query 3 --num-workers 2 --timeout 150 --model claude-opus-5-5 --verbose `
        1> "$W\result-$($j.tag).json" 2> "$W\log-$($j.tag).txt"
    $errs = 0
    Select-String -Path "$W\log-$($j.tag).txt" -Pattern 'to/err=(\d+)' | ForEach-Object { $errs += [int]$_.Matches[0].Groups[1].Value }
    "{0}: exit {1}, {2:N0}s, errored runs: {3}" -f $j.tag, $LASTEXITCODE, ((Get-Date) - $t).TotalSeconds, $errs
    $left = Get-CimInstance Win32_Process -Filter "Name='claude.exe'" | Where-Object { $_.CommandLine -match ' -p ' -and $_.CommandLine -match 'stream-json' }
    foreach ($p in $left) { Stop-Process -Id $p.ProcessId -Force -ErrorAction SilentlyContinue }
    Remove-Item "$W\root-$($j.skill)\.claude\commands\*.md" -ErrorAction SilentlyContinue
    if ($errs -gt 0) { "STOPPING BATCH: $($j.tag) had $errs errored runs (likely usage limit). Remaining skills not run."; break }
}

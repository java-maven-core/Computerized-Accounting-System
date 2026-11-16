# Runs the trigger evals for the given CAS skills, one after another.
param([string[]]$Skills = @('cas-posting-engine-accounting','cas-ph-tax-bir-compliance','cas-javafx-ui-reports'))
$ErrorActionPreference = 'Continue'
$env:Path = [Environment]::GetEnvironmentVariable('Path','Machine') + ';' + [Environment]::GetEnvironmentVariable('Path','User')
$env:PYTHONUTF8 = '1'
$W = 'C:\Users\User\AppData\Local\Temp\claude\8019884e0f924205\82f9f430-4693-42c2-9023-983e3eef1296\scratchpad\skill-evals'
$env:PYTHONPATH = $W
foreach ($s in $Skills) {
    $t = Get-Date
    Set-Location "$W\root-$s"
    python -m scripts.run_eval --eval-set "$W\evals-$s.json" `
        --skill-path "D:\Computerized Accounting System\.claude\skills\$s" `
        --runs-per-query 3 --num-workers 5 --timeout 150 --model claude-opus-5-5 --verbose `
        1> "$W\result-$s.json" 2> "$W\log-$s.txt"
    "{0}: exit {1}, {2:N0}s" -f $s, $LASTEXITCODE, ((Get-Date) - $t).TotalSeconds
}

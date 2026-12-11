# Gera Personas\index.js: a lista das personas que existem de fato nas pastas.
# Coloque este arquivo na pasta Personas (a que tem uma subpasta por persona) e execute,
# ou de dois cliques em gerar-indice-personas.bat. Rode de novo sempre que adicionar ou remover modelos.
# Regra: dentro de cada pasta, usa PS<id>.js; so cai para PSZ<id>.js se nao houver PS.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$best = @{}

foreach ($dir in Get-ChildItem -LiteralPath $root -Directory) {
    foreach ($f in Get-ChildItem -LiteralPath $dir.FullName -File -Filter '*.js') {
        if ($f.Extension -ne '.js') { continue }
        if ($f.BaseName -match '^(PSZ?)(\d{4})') {
            $prefix = $Matches[1].ToUpper()
            $id = $Matches[2]
            $exact = $f.BaseName -match '^PSZ?\d{4}$'
            $rank = 0
            if ($prefix -ne 'PS') { $rank += 10 }
            if (-not $exact) { $rank += 1 }
            if (-not $best.ContainsKey($id) -or $rank -lt $best[$id].Rank) {
                $best[$id] = @{ Rank = $rank; Dir = $dir.Name; File = $f.Name }
            }
        }
    }
}

function Q([string]$s) { '"' + $s.Replace('\', '\\').Replace('"', '\"') + '"' }

$nl = [Environment]::NewLine
$lines = foreach ($id in ($best.Keys | Sort-Object)) {
    $e = $best[$id]
    '[' + (Q $id) + ',' + (Q $e.Dir) + ',' + (Q $e.File) + ']'
}
$js = 'window.PERSONA_INDEX=[' + $nl + ($lines -join (',' + $nl)) + $nl + '];' + $nl
$out = Join-Path $root 'index.js'
[System.IO.File]::WriteAllText($out, $js, (New-Object System.Text.UTF8Encoding($false)))
Write-Host ("OK: {0} personas listadas em {1}" -f $best.Count, $out)

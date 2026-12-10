param([Parameter(Mandatory=$true)][string]$RunName,[ValidateRange(1,1800)][int]$Seconds=300)
if($RunName -notmatch '^[a-zA-Z0-9_-]+$'){throw 'Nome inválido'}
$dir=Join-Path $PSScriptRoot '../results'; New-Item -ItemType Directory -Force $dir | Out-Null
$end=(Get-Date).AddSeconds($Seconds)
while((Get-Date) -lt $end){
 $now=(Get-Date).ToString('o')
 Get-Process -Name java,k6 -ErrorAction SilentlyContinue | ForEach-Object {
  [pscustomobject]@{time=$now;process=$_.ProcessName;pid=$_.Id;cpu_seconds=$_.CPU;working_set_bytes=$_.WorkingSet64;private_bytes=$_.PrivateMemorySize64} | Export-Csv (Join-Path $dir "$RunName-process.csv") -Append -NoTypeInformation
 }
 docker stats --no-stream --format '{{json .}}' rota-facil-database rota-facil-minio | ForEach-Object {if($_){$r=$_|ConvertFrom-Json;[pscustomobject]@{time=$now;name=$r.Name;cpu=$r.CPUPerc;memory=$r.MemUsage;memory_percent=$r.MemPerc}|Export-Csv (Join-Path $dir "$RunName-docker.csv") -Append -NoTypeInformation}}
 Start-Sleep -Seconds 5
}

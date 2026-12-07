# Parte de mvnw.cmd: descarga Maven si falta e IMPRIME (solo) la ruta de Maven.
# Los argumentos de Maven los pasa mvnw.cmd directamente, sin pasar por PowerShell.
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$propsFile = Join-Path $PSScriptRoot 'maven-wrapper.properties'
$line = Get-Content $propsFile | Where-Object { $_ -match '^distributionUrl=' } | Select-Object -First 1
if (-not $line) { [Console]::Error.WriteLine("mvnw: falta distributionUrl en $propsFile"); exit 1 }
$url = ($line -split '=', 2)[1].Trim()

$file = [IO.Path]::GetFileName($url)
$name = $file -replace '-bin\.(zip|tar\.gz)$', ''
$sha = [Security.Cryptography.SHA256]::Create()
$hash = ([BitConverter]::ToString($sha.ComputeHash([Text.Encoding]::UTF8.GetBytes($url))) -replace '-', '').Substring(0, 16)
$userHome = if ($env:MAVEN_USER_HOME) { $env:MAVEN_USER_HOME } else { Join-Path $HOME '.m2' }
$mavenHome = Join-Path $userHome "wrapper\dists\$name\$hash"
$mvnCmd = Join-Path $mavenHome 'bin\mvn.cmd'

if (-not (Test-Path $mvnCmd)) {
    [Console]::Error.WriteLine("mvnw: descargando $url")
    $tmp = Join-Path ([IO.Path]::GetTempPath()) ("mvnw-" + [Guid]::NewGuid())
    New-Item -ItemType Directory -Path $tmp | Out-Null
    try {
        $zip = Join-Path $tmp $file
        Invoke-WebRequest -Uri $url -OutFile $zip -UseBasicParsing
        Expand-Archive -Path $zip -DestinationPath (Join-Path $tmp 'x') -Force
        $extracted = Get-ChildItem (Join-Path $tmp 'x') -Directory | Select-Object -First 1
        New-Item -ItemType Directory -Path (Split-Path -Parent $mavenHome) -Force | Out-Null
        if (Test-Path $mavenHome) { Remove-Item $mavenHome -Recurse -Force }
        Move-Item $extracted.FullName $mavenHome
    } finally {
        Remove-Item $tmp -Recurse -Force -ErrorAction SilentlyContinue
    }
}
Write-Output $mavenHome

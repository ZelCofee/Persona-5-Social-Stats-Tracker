[CmdletBinding()]
param(
	[Parameter(Mandatory = $true)]
	[ValidatePattern('^\d+\.\d+\.\d+$')]
	[string]$VersionName,

	[Parameter(Mandatory = $true)]
	[ValidateRange(1, 2147483647)]
	[int]$VersionCode
)

$root = Split-Path -Parent $PSScriptRoot
$targets = @(
	@{ Path = 'index.html'; Kind = 'html' },
	@{ Path = 'www\index.html'; Kind = 'html' },
	@{ Path = 'android\app\src\main\assets\index.html'; Kind = 'html' },
	@{ Path = 'android\app\build.gradle'; Kind = 'gradle' },
	@{ Path = 'android\android\app\build.gradle'; Kind = 'gradle' }
)

foreach ($target in $targets) {
	$path = Join-Path $root $target.Path
	$content = [System.IO.File]::ReadAllText($path)

	if ($target.Kind -eq 'html') {
		$pattern = '<meta name="app-version" content="[^"]+">'
		if ([regex]::Matches($content, $pattern).Count -ne 1) {
			throw "Expected exactly one app-version meta tag in $($target.Path)."
		}
		$replacement = "<meta name=`"app-version`" content=`"$VersionName`">"
		$content = [regex]::Replace($content, $pattern, $replacement)
	}
	else {
		$codePattern = '(?m)^(\s*versionCode\s+)\d+\s*$'
		$namePattern = '(?m)^(\s*versionName\s+)"[^"]+"\s*$'
		if ([regex]::Matches($content, $codePattern).Count -ne 1 -or
			[regex]::Matches($content, $namePattern).Count -ne 1) {
			throw "Expected exactly one Android versionCode and versionName in $($target.Path)."
		}
		$content = [regex]::Replace($content, $codePattern, "`$1$VersionCode")
		$content = [regex]::Replace($content, $namePattern, "`$1`"$VersionName`"")
	}

	[System.IO.File]::WriteAllText($path, $content)
}

Write-Host "Updated web and Android versions to $VersionName (versionCode $VersionCode)."

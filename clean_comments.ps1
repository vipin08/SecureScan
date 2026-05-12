$paths = @("zap/src", "buildSrc/src")
$validPaths = $paths | Where-Object { Test-Path $_ }
if (-not $validPaths) {
    Write-Error "No valid paths found."
    exit 1
}

$files = Get-ChildItem -Path $validPaths -Include *.java, *.kt -Recurse
$totalFiles = 0
$totalCommentsRemoved = 0

foreach ($file in $files) {
    try {
        $content = Get-Content $file.FullName -Raw -ErrorAction Stop
        if ([string]::IsNullOrWhiteSpace($content)) { continue }
        
        $multiMatches = [regex]::Matches($content, '/\*[\s\S]*?\*/')
        $totalCommentsRemoved += $multiMatches.Count
        $content = [regex]::Replace($content, '/\*[\s\S]*?\*/', '')
        
        $singleMatches = [regex]::Matches($content, '//.*')
        $totalCommentsRemoved += $singleMatches.Count
        $content = [regex]::Replace($content, '//.*', '')
        
        $content = $content -replace '(?m)^\s+$', ''
        $content = $content -replace '(\r?\n){3,}', "`$1`$1"
        
        Set-Content $file.FullName ($content.Trim()) -ErrorAction Stop
        $totalFiles++
    } catch {
        Write-Warning "Failed to process $($file.FullName): $($_.Exception.Message)"
    }
}

Write-Host "Total files processed: $totalFiles"
Write-Host "Total comment blocks removed: $totalCommentsRemoved"

$m2 = "C:\Users\santo\.m2\repository"
$jars = Get-ChildItem $m2 -Recurse -Filter "*.jar" | Where-Object { 
    $_.FullName -notmatch "slf4j-api-1\." -and 
    $_.FullName -notmatch "commons-logging-1\." -and 
    $_.FullName -notmatch "log4j-1\."
} | Select-Object -ExpandProperty FullName

$cp = "target/classes;" + ($jars -join ";")
Write-Host "Starting DSMS Backend on http://localhost:8080 ..."
java -cp $cp com.dsms.DsmsApplication

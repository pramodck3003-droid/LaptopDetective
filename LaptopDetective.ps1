# LAPTOP DETECTIVE MOBILE
# Windows 10 / Windows 11 (Run PowerShell as Administrator)
# Visible, read-only local network inspection

$Port = 8765
$Listener = New-Object System.Net.HttpListener
$Listener.Prefixes.Add("http://+:$Port/")

function Get-LaptopInfo {
    $os = Get-CimInstance Win32_OperatingSystem
    $pc = Get-CimInstance Win32_ComputerSystem
    $bios = Get-CimInstance Win32_BIOS
    $cpu = Get-CimInstance Win32_Processor | Select-Object -First 1

    $disks = Get-CimInstance Win32_DiskDrive |
    ForEach-Object {
        @{
            Model = $_.Model
            CapacityGB = [math]::Round($_.Size / 1GB, 2)
        }
    }

    $battery = Get-CimInstance Win32_Battery |
    Select-Object -First 1

    return @{
        ComputerName = $env:COMPUTERNAME
        Manufacturer = $pc.Manufacturer
        Model = $pc.Model
        SerialNumber = $bios.SerialNumber
        BIOS = $bios.SMBIOSBIOSVersion
        Windows = $os.Caption
        Build = $os.BuildNumber
        InstallDate = $os.InstallDate
        Processor = $cpu.Name
        RAM_GB = [math]::Round(
            $pc.TotalPhysicalMemory / 1GB, 2
        )
        Disks = @($disks)
        Battery = @{
            Status = $battery.Status
            Charge = $battery.EstimatedChargeRemaining
        }
    }
}

$html = @'
<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Laptop Detective</title>
<style>
body { background:#101827; color:white; font-family:Arial; padding:20px; }
.card { background:#24344a; padding:15px; margin:12px 0; border-radius:12px; overflow-wrap:anywhere; }
button { background:#21c58e; padding:15px; border:0; border-radius:10px; font-weight:bold; }
</style>
</head>
<body>
<h2>🔎 Laptop Detective</h2>
<p>Second-hand laptop inspection</p>
<button onclick="inspect()">START INSPECTION</button>
<div id="results"></div>
<script>
async function inspect() {
    const response = await fetch('/api/inspect');
    const data = await response.json();
    let output = "";
    function add(name,value) {
        output += `<div class="card"><b>${name}</b><br>${value ?? "Not available"}</div>`;
    }
    add("Laptop Model",data.Model);
    add("Manufacturer",data.Manufacturer);
    add("Serial Number",data.SerialNumber);
    add("Windows",data.Windows);
    add("Processor",data.Processor);
    add("RAM",data.RAM_GB + " GB");
    add("Battery",JSON.stringify(data.Battery));
    add("Storage",JSON.stringify(data.Disks));
    document.getElementById("results").innerHTML = output;
}
</script>
</body>
</html>
'@

function Send-Response($ctx,$type,$body) {
    $bytes = [Text.Encoding]::UTF8.GetBytes($body)
    $ctx.Response.ContentType = $type
    $ctx.Response.ContentLength64 = $bytes.Length
    $ctx.Response.OutputStream.Write($bytes,0,$bytes.Length)
    $ctx.Response.Close()
}

Write-Host "LAPTOP DETECTIVE STARTED" -ForegroundColor Green

Get-NetIPAddress -AddressFamily IPv4 |
Where-Object {
    $_.IPAddress -notlike "127.*" -and
    $_.IPAddress -notlike "169.254.*"
} |
ForEach-Object {
    Write-Host "Enter this IP in Android App: $($_.IPAddress)"
}

try {
    $Listener.Start()
    while ($Listener.IsListening) {
        $ctx = $Listener.GetContext()
        if ($ctx.Request.Url.AbsolutePath -eq "/api/inspect") {
            $json = Get-LaptopInfo | ConvertTo-Json -Depth 6
            Send-Response $ctx "application/json" $json
        }
        elseif ($ctx.Request.Url.AbsolutePath -eq "/") {
            Send-Response $ctx "text/html" $html
        }
        else {
            $ctx.Response.StatusCode = 404
            $ctx.Response.Close()
        }
    }
}
finally {
    $Listener.Stop()
    $Listener.Close()
}

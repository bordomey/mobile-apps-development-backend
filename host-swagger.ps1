# PowerShell script to host Swagger UI for Vacancy Management API

# Check if running as administrator (required for some network operations)
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)

Write-Host "Vacancy Management API - Swagger UI Server" -ForegroundColor Green
Write-Host "===========================================" -ForegroundColor Green

# Get the directory where the script is located
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Write-Host "Serving files from: $scriptDir" -ForegroundColor Yellow

# Check if required files exist
$openapiFile = Join-Path $scriptDir "openapi.yaml"
$swaggerFile = Join-Path $scriptDir "swagger.html"

if (-not (Test-Path $openapiFile)) {
    Write-Host "Error: openapi.yaml not found in $scriptDir" -ForegroundColor Red
    Write-Host "Please ensure the OpenAPI specification file exists." -ForegroundColor Red
    Pause
    Exit 1
}

if (-not (Test-Path $swaggerFile)) {
    Write-Host "Error: swagger.html not found in $scriptDir" -ForegroundColor Red
    Write-Host "Please ensure the Swagger UI HTML file exists." -ForegroundColor Red
    Pause
    Exit 1
}

# Try to find an available port starting from 8080
$port = 8080
$portFound = $false

while (-not $portFound -and $port -lt 8100) {
    try {
        $tcpClient = New-Object System.Net.Sockets.TcpClient
        $tcpClient.Connect("localhost", $port)
        $tcpClient.Close()
        Write-Host "Port $port is in use, trying next port..." -ForegroundColor Yellow
        $port++
    } catch {
        $portFound = $true
        Write-Host "Using port $port" -ForegroundColor Green
    }
}

if (-not $portFound) {
    Write-Host "Error: Could not find an available port between 8080-8099" -ForegroundColor Red
    Pause
    Exit 1
}

# Create HTTP listener
try {
    $listener = New-Object System.Net.HttpListener
    $listener.Prefixes.Add("http://localhost:$port/")
    $listener.Start()
    
    Write-Host "Server started successfully!" -ForegroundColor Green
    Write-Host "Access the API documentation at: http://localhost:$port/swagger.html" -ForegroundColor Cyan
    Write-Host "Access the OpenAPI specification at: http://localhost:$port/openapi.yaml" -ForegroundColor Cyan
    Write-Host "Press Ctrl+C to stop the server" -ForegroundColor Yellow
    
    # Handle incoming requests
    while ($listener.IsListening) {
        $context = $listener.GetContext()
        $request = $context.Request
        $response = $context.Response
        
        $url = $request.Url.AbsolutePath
        Write-Host "[$(Get-Date -Format "HH:mm:ss")] $($request.HttpMethod) $url" -ForegroundColor Gray
        
        try {
            # Serve swagger.html
            if ($url -eq "/swagger.html" -or $url -eq "/") {
                $filePath = $swaggerFile
                if (Test-Path $filePath) {
                    $buffer = [System.IO.File]::ReadAllBytes($filePath)
                    $response.ContentType = "text/html"
                    $response.ContentLength64 = $buffer.Length
                    $response.OutputStream.Write($buffer, 0, $buffer.Length)
                } else {
                    $response.StatusCode = 404
                }
            }
            # Serve openapi.yaml
            elseif ($url -eq "/openapi.yaml") {
                $filePath = $openapiFile
                if (Test-Path $filePath) {
                    $buffer = [System.IO.File]::ReadAllBytes($filePath)
                    $response.ContentType = "application/yaml"
                    $response.ContentLength64 = $buffer.Length
                    $response.OutputStream.Write($buffer, 0, $buffer.Length)
                } else {
                    $response.StatusCode = 404
                }
            }
            # Serve swagger-ui assets (CSS and JS)
            elseif ($url -like "/swagger-ui*") {
                # For simplicity in this study project, we'll redirect to CDN
                # In a production environment, you might want to serve local copies
                $cdnUrl = "https://unpkg.com" + $url
                $response.Redirect($cdnUrl)
            }
            # Default 404 for other paths
            else {
                $response.StatusCode = 404
                $buffer = [System.Text.Encoding]::UTF8.GetBytes("<html><body><h1>404 - Not Found</h1><p>The requested resource was not found.</p></body></html>")
                $response.ContentLength64 = $buffer.Length
                $response.OutputStream.Write($buffer, 0, $buffer.Length)
            }
        } catch {
            Write-Host "Error processing request: $_" -ForegroundColor Red
            $response.StatusCode = 500
        }
        
        $response.Close()
    }
} catch {
    Write-Host "Error starting server: $_" -ForegroundColor Red
    if (-not $isAdmin) {
        Write-Host "Try running this script as Administrator" -ForegroundColor Yellow
    }
} finally {
    if ($listener) {
        $listener.Stop()
    }
}
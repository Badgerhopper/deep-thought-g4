$ErrorActionPreference='Stop'
$project=Split-Path $PSScriptRoot -Parent
$models=Join-Path $project 'app\src\main\assets\models'
New-Item -ItemType Directory -Force $models | Out-Null
$items=@(
 @{Name='yunet.onnx'; Url='https://media.githubusercontent.com/media/opencv/opencv_zoo/main/models/face_detection_yunet/face_detection_yunet_2023mar.onnx'; Bytes=232589; SHA256='8f2383e4dd3cfbb4553ea8718107fc0423210dc964f9f4280604804ed2552fa4'},
 @{Name='sface.onnx'; Url='https://media.githubusercontent.com/media/opencv/opencv_zoo/main/models/face_recognition_sface/face_recognition_sface_2021dec.onnx'; Bytes=38696353; SHA256='0ba9fbfa01b5270c96627c4ef784da859931e02f04419c829e83484087c34e79'}
)
foreach($item in $items){
 $target=Join-Path $models $item.Name
 if((Test-Path -LiteralPath $target) -and ((Get-FileHash -LiteralPath $target -Algorithm SHA256).Hash.ToLowerInvariant() -eq $item.SHA256)){Write-Output "Verified existing $($item.Name)";continue}
 $part=Join-Path $models ($item.Name+'.part')
 Write-Output "Downloading $($item.Name) from OpenCV Zoo"
 Invoke-WebRequest -Uri $item.Url -OutFile $part -UseBasicParsing
 if((Get-Item -LiteralPath $part).Length -ne $item.Bytes -or (Get-FileHash -LiteralPath $part -Algorithm SHA256).Hash.ToLowerInvariant() -ne $item.SHA256){throw "Model verification failed: $($item.Name). Neural build must not be used."}
 Move-Item -LiteralPath $part -Destination $target -Force
 Write-Output "Verified $($item.Name)"
}
Write-Output 'Models verified. In Android Studio sync and generate the debug APK. First build needs Internet; installed app does not.'

local fileName = Application.persistentDataPath .. "/test"
local file = io.open (fileName, "rb")
if file then
	file:close()
	os.remove(fileName)
else
	local file = io.open (fileName, "wb")
	if file then
		file:close()
		os.remove(fileName)
	else
		Application.Quit()
	end
end
if io.open('/system/bin/nox',"r") or
io.open('/system/bin/ttVM-prop',"r") or
io.open('/system/bin/bstfolderd',"r") or
io.open('/system/bin/droid4x',"r") or
io.open('/system/bin/microvirtd',"r") or
io.open('/system/bin/windroyed',"r") or
io.open('/system/bin/nemuVM-prop',"r") or
io.open('/sys/module/vboxsf',"r") or
io.open('/system/bin/androVM-vbox-sf',"r") or
io.open('/mnt/internal_sd/redfinger-main',"r") or
io.open('/mnt/internal_sd/qicloud',"r") or
io.open('/system/priv-app/Qicloud.apk',"r") or
io.open('/system/app/RedFingerFileManager.apk',"r") or
io.open('/system/app/RedFingerAppStore.apk',"r") or
io.open('/system/app/RedFingerSettings.apk',"r") or
io.open('/sdcard/Android/data/com.redfinger.appstore',"r") or
io.open('/mnt/internal_sd/Android/data/com.redfinger.gamemanage',"r")  or
io.open('/storage/emulated/0/MobileAnJian',"r") or
io.open('/storage/emulated/0/xysdk',"r") or
io.open('/system/app/YpLauncher',"r") or
io.open('/system/app/YpService',"r") or
io.open('/mnt/internal_sd/RedFingerGameManager_Download',"r") then
Application.Quit() end

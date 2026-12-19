from pathlib import Path
import shutil,re
w=Path('work')
b=w/'build'
b.mkdir(exist_ok=True)
shutil.copy(w/'src/apktool.yml',b)
shutil.copytree(w/'src/smali_classes3',b/'smali',dirs_exist_ok=True)
root=b/'smali/com/samsung/android/app/galaxyraw'
def hook(file,method,call,args=''):
 p=root/(file+'.smali')
 s=p.read_text(encoding='utf8')
 pattern=r'(^\.method [^\n]* '+re.escape(method)+r'\([^\n]*\n    \.locals \d+\n)'
 s,n=re.subn(pattern,lambda m:m[1]+'    invoke-static/range {'+args+'}, Ltrail/Interval;->'+call+'\n',s,flags=re.M)
 assert n==1,(file,method,n)
 p.write_text(s,encoding='utf8')
hook('GalaxyRaw','onResume','attach(Landroid/app/Activity;)V','p0 .. p0')
hook('GalaxyRaw','onPause','detach(Landroid/app/Activity;)V','p0 .. p0')
p=root/'layer/keyscreen/centerbutton/CenterButtonPresenter.smali'
s=p.read_text(encoding='utf8')
i=s.index('    return-void',s.index('constructor <init>'))
p.write_text(s[:i]+'    invoke-static/range {p0 .. p0}, Ltrail/Interval;->bind(Ljava/lang/Object;)V\n'+s[i:],encoding='utf8')
for name,signal in [('Completed','complete'),('Cancelled','fail'),('Interrupted','fail'),('Started','started')]:
 hook('shootingmode/abstraction/AbstractShootingModePresenter','onCapture'+name,signal+'()V')
p=root/'engine/PictureProcessor$PictureSavingTask.smali'
s=p.read_text(encoding='utf8')
i=s.index('->saveRawImage()Z')+len('->saveRawImage()Z')
assert 'goto' in s[i:i+28]
p.write_text(s[:i]+'\n    move-result v1\n    invoke-static {v1}, Ltrail/Interval;->saved(Z)V\n'+s[i:],encoding='utf8')
y=b/'apktool.yml'
y.write_text(y.read_text(encoding='utf8').replace('minSdkVersion: 36','minSdkVersion: 28'),encoding='utf8')
y.write_text(y.read_text(encoding='utf8').split('unknownFiles:')[0],encoding='utf8')
# Third-party apps cannot query Samsung's privileged display cutout policy.
p=root/'CameraApplication.smali'
s=p.read_text(encoding='utf8')
i=s.index('    invoke-virtual {v0, v1, v2}, Landroid/app/SemActivityTaskManager;->getCameraCutoutSetting')
j=s.index('    invoke-virtual {p0, p0}, Landroid/app/Application;->registerActivityLifecycleCallbacks',i)
p.write_text(s[:i]+s[j:],encoding='utf8')
p=root/'util/PermissionUtils.smali'
s=p.read_text(encoding='utf8')
for last in (10,9):
 i=s.index('    const-string v5, "android.permission.MANAGE_EXTERNAL_STORAGE"')
 j=s.index('    filled-new-array/range {v3 .. v%d}'%last,i)
 s=s[:i]+'    move-object v5, v4\n    move-object v4, v3\n'+s[s.index('    const-string v6,',i):j]+s[j:].replace('{v3 .. v%d}'%last,'{v4 .. v%d}'%last,1)
p.write_text(s,encoding='utf8')
# Use runtime camera and media permissions only. Android still enforces scoped storage.
i=s.index('    invoke-static {}, Landroid/os/Environment;->isExternalStorageManager()Z')
j=s.index('    :cond_0',i)
p.write_text(s[:i]+s[j:],encoding='utf8')
p=root/'core2/util/SemWrapper.smali'
s=p.read_text(encoding='utf8').replace('Landroid/app/ActivityManager;->semGetCurrentUser()I','Landroid/os/UserHandle;->semGetMyUserId()I')
p.write_text(s,encoding='utf8')
# Do not subscribe to Samsung's privileged global postprocessing observer.
p=root/'core2/processor/PostProcessor.smali'
s=p.read_text(encoding='utf8')
i=s.index('.method private initializeStateObserver()V')
j=s.index('.end method',i)
p.write_text(s[:i]+'.method private initializeStateObserver()V\n    .locals 0\n    return-void\n'+s[j:],encoding='utf8')
p=root/'VoiceRecognizer.smali'
s=p.read_text(encoding='utf8').replace('invoke-virtual {p0, v1}, Lcom/samsung/android/speech/SemSpeechRecognizer;->startRecognition(I)V','nop')
p.write_text(s,encoding='utf8')
for method in ('registerCallStateListeners','unregisterCallStateListeners'):
 p=root/'GalaxyRaw.smali'
 s=p.read_text(encoding='utf8')
 i=s.index('.method private '+method+'()V')
 j=s.index('.end method',i)
 p.write_text(s[:i]+'.method private '+method+'()V\n    .locals 0\n    return-void\n'+s[j:],encoding='utf8')
p=root/'core2/util/NativeUtils.smali'
s=p.read_text(encoding='utf8').replace('Lcom/samsung/android/app/galaxyraw/core2/util/NativeUtils;->nativePutByteBufferFromImage','Ltrail/Planes;->copy')
p.write_text(s,encoding='utf8')
for method in ('nativeGetBufferFromImage','nativeGetJpegSize','nativeGetDataSpaceFromImage'):
 s=s.replace('Lcom/samsung/android/app/galaxyraw/core2/util/NativeUtils;->'+method,'Ltrail/Planes;->'+method)
p.write_text(s,encoding='utf8')
p=root/'core2/util/FileUtils.smali'
s=p.read_text(encoding='utf8').replace('"/data/sec"','"/data/user/0/com.samsung.android.app.trailshot/cache"').replace('"/data/vendor"','"/data/user/0/com.samsung.android.app.trailshot/cache/vendor"').replace('/data/user/0/com.samsung.android.app.galaxyraw/files/.dump','/data/user/0/com.samsung.android.app.trailshot/cache/.dump')
p.write_text(s,encoding='utf8')
p=root/'core2/device/CamDeviceImpl.smali'
s=p.read_text(encoding='utf8')
s,n=re.subn(r'(Landroid/media/ImageReader;->newInstance\(IIII\)Landroid/media/ImageReader;\s+move-result-object (v\d+))',r'\1\n    invoke-static {\2}, Ltrail/Raw;->reader(Landroid/media/ImageReader;)V',s)
assert n==5
p.write_text(s,encoding='utf8')
for file,name,code in [
 ('CamDevicePrevCaptureCallback','onCaptureCompleted','    invoke-static/range {p1 .. p3}, Ltrail/Raw;->preview(Landroid/hardware/camera2/CameraCaptureSession;Landroid/hardware/camera2/CaptureRequest;Landroid/hardware/camera2/TotalCaptureResult;)V'),
 ('CamDevicePicTypeImgAvailableCallback','onImageAvailable','''    invoke-static/range {p1 .. p1}, Ltrail/Raw;->take(Landroid/media/ImageReader;)Z
    move-result v0
    if-eqz v0, :original_reader
    return-void
    :original_reader''')]:
 p=root/('core2/device/'+file+'.smali')
 s=p.read_text(encoding='utf8')
 i=s.index('\n',s.index('    .locals',s.index(' '+name+'(')))
 p.write_text(s[:i]+'\n'+code+s[i:],encoding='utf8')
hook('shootingmode/pro/ProPresenter','onStartPreviewCompleted','pro(Ljava/lang/Object;)V','p0 .. p0')
p=root/'shootingmode/pro/ProPresenter.smali'
with p.open('a',encoding='utf8') as f:
 f.write("""
.method public intervalTime()J
    .locals 2
    iget-object v0, p0, Lcom/samsung/android/app/galaxyraw/shootingmode/abstraction/AbstractShootingModePresenter;->mCameraSettings:Lcom/samsung/android/app/galaxyraw/interfaces/CameraSettings;
    invoke-interface {v0}, Lcom/samsung/android/app/galaxyraw/interfaces/CameraSettings;->getShutterSpeed()I
    move-result v0
    invoke-static {v0}, Lcom/samsung/android/app/galaxyraw/util/MakerParameter;->getExposureTime(I)J
    move-result-wide v0
    return-wide v0
.end method
""")
# Disable the app's own sound player; leave device volume unchanged.
p=root/'audio/SoundManager$PlaySoundRunnable.smali'
s=p.read_text(encoding='utf8')
i=s.index('.method public run()V')
j=s.index('.end method',i)
p.write_text(s[:i]+'.method public run()V\n    .locals 0\n    return-void\n'+s[j:],encoding='utf8')
# Attach the active camera ID to picture stream creation.
p=root/'core2/device/CamDeviceImpl.smali'
s=p.read_text(encoding='utf8')
old='invoke-static {v5, v1, v3, p3}, Landroid/media/ImageReader;->newInstance(IIII)Landroid/media/ImageReader;'
assert s.count(old)==1
s=s.replace(old,'''iget-object v7, p0, Lcom/samsung/android/app/galaxyraw/core2/device/CamDeviceImpl;->h:Ljava/lang/String;
    invoke-static {v5, v1, v3, p3, v7}, Ltrail/Raw;->pictureReader(IIIILjava/lang/String;)Landroid/media/ImageReader;''')
p.write_text(s,encoding='utf8')
# Adjust only the physical telephoto camera's preview settings.
p=root/'engine/request/MakerPublicSettings.smali'
s=p.read_text(encoding='utf8')
i=s.index('\n',s.index('.end annotation',s.index('.method public set(')))
p.write_text(s[:i]+"""
    invoke-static {p1, p2}, Ltrail/Raw;->physicalSetting(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object p2
"""+s[i:],encoding='utf8')
p=root/'shootingmode/pro/ProPresenter.smali'
with p.open('a',encoding='utf8') as f:
 for name,method in [('intervalFormat','getPictureFormat'),('intervalMeter','getExposureMetering')]:
  f.write(f"""
.method public {name}()I
    .locals 1
    iget-object v0, p0, Lcom/samsung/android/app/galaxyraw/shootingmode/abstraction/AbstractShootingModePresenter;->mCameraSettings:Lcom/samsung/android/app/galaxyraw/interfaces/CameraSettings;
    invoke-interface {{v0}}, Lcom/samsung/android/app/galaxyraw/interfaces/CameraSettings;->{method}()I
    move-result v0
    return v0
.end method
""")
p=root/'shootingmode/pro/ProPresenter.smali'
s=p.read_text(encoding='utf8')
i=s.index('.method public intervalFormat()I')
j=s.index('.end method',i)
s=s[:i]+s[i:j].replace('.locals 1','.locals 2').replace('invoke-interface {v0}, Lcom/samsung/android/app/galaxyraw/interfaces/CameraSettings;->getPictureFormat()I','''sget-object v1, Lcom/samsung/android/app/galaxyraw/interfaces/CameraSettings$Key;->PICTURE_SAVE_OPTION:Lcom/samsung/android/app/galaxyraw/interfaces/CameraSettings$Key;
    invoke-interface {v0, v1}, Lcom/samsung/android/app/galaxyraw/interfaces/CameraSettings;->get(Lcom/samsung/android/app/galaxyraw/interfaces/CameraSettings$Key;)I''')+s[j:]
p.write_text(s,encoding='utf8')
# Labs must use Samsung's own shutter and finished multi-frame output.
p=root/'shootingmode/pro/ProPresenter.smali'
with p.open('a',encoding='utf8') as f:
 f.write("""
.method public intervalLab()I
    .locals 1
    iget-object v0, p0, Lcom/samsung/android/app/galaxyraw/shootingmode/abstraction/AbstractShootingModePresenter;->mCameraSettings:Lcom/samsung/android/app/galaxyraw/interfaces/CameraSettings;
    invoke-interface {v0}, Lcom/samsung/android/app/galaxyraw/interfaces/CameraSettings;->getLabMenu()I
    move-result v0
    return v0
.end method
""")
for lab in ['MultiExposure','Astro']:
 p=root/('engine/PictureCallbackManager$'+lab+'PictureCallbackManager.smali')
 s=p.read_text(encoding='utf8')
 old='invoke-virtual {p2, p1, v0, v1, v2}, Lcom/samsung/android/app/galaxyraw/engine/PictureProcessor;->process(Ljava/nio/ByteBuffer;JLcom/samsung/android/app/galaxyraw/interfaces/InternalEngine$PictureSavingType;)V'
 assert s.count(old)==2
 s=s.replace(old,'invoke-static {p1, v0, v1, v2}, Ltrail/Raw;->save'+lab+'(Ljava/nio/ByteBuffer;JLjava/lang/Object;)V')
 p.write_text(s,encoding='utf8')
# A completed sequence can still have its final CaptureResult deferred when the
# vendor shutter flag never arrived. Reuse Samsung's shutter dispatch AND drain,
# so that its request queue and the image processor both receive completion.
p=root/'core2/device/CamDeviceMultiPicCaptureCallback.smali'
s=p.read_text(encoding='utf8')
i=s.index('    .locals 2',s.index('.method public final onCaptureSequenceCompleted('))
i=s.index('\n',i)
start=s.index('    iget-object p2, p0,',s.index('    if-eqz p2, :cond_4',s.index('Ljava/util/Objects;->equals',s.index('.method public final onCaptureProgressed('))))
end=s.index('    :cond_4',start)
dispatch=s[start:end].replace('p3','v9')
assert 'getSendShutterHandler' in dispatch and '->g:Landroid/util/Pair;' in dispatch
s=s[:i]+"""
    iget-object v0, p0, Lcom/samsung/android/app/galaxyraw/core2/device/CamDeviceMultiPicCaptureCallback;->g:Landroid/util/Pair;
    if-eqz v0, :interval_continue
    iget-object v0, v0, Landroid/util/Pair;->second:Ljava/lang/Object;
    check-cast v0, Landroid/hardware/camera2/CaptureResult;
    invoke-direct {p0, p1, v0}, Lcom/samsung/android/app/galaxyraw/core2/device/CamDeviceMultiPicCaptureCallback;->intervalFinish(Landroid/hardware/camera2/CameraCaptureSession;Landroid/hardware/camera2/CaptureResult;)V
    :interval_continue
"""+s[i:]
s+="""
.method private intervalFinish(Landroid/hardware/camera2/CameraCaptureSession;Landroid/hardware/camera2/CaptureResult;)V
    .locals 10
    move-object v9, p2
"""+dispatch+"""
    :goto_1
    return-void
.end method
"""
p.write_text(s,encoding='utf8')
# Use the same device mapping and minimum zoom levels as Samsung's lens buttons.
p=root/'engine/ZoomController.smali'
s=p.read_text(encoding='utf8')
i=s.index('    float-to-int p2, p2',s.index(' getMinZoomLevel(II)I'))
i=s.index('\n',i)
s=s[:i]+"""
    invoke-static {p1}, Lcom/samsung/android/app/galaxyraw/engine/request/CameraId;->getDeviceId(I)I
    move-result v0
    invoke-static {v0, p2}, Ltrail/Raw;->lensLevel(II)V
"""+s[i:]
p.write_text(s,encoding='utf8')

# Use the same AndroidX preferences as the stock settings screen.
(b/'smali/trail').mkdir(exist_ok=True)
shutil.copy('outputs/LosslessPreference.smali',b/'smali/trail')
p=root/'setting/PreferenceSettingFragment.smali'
s=p.read_text(encoding='utf8')
i=s.index('    return-void',s.index('->initialize(Ljava/lang/String;)V',s.index('.method public onCreatePreferences(')))
s=s[:i]+"""
    invoke-virtual {p0}, Landroidx/preference/PreferenceFragmentCompat;->getPreferenceScreen()Landroidx/preference/PreferenceScreen;
    move-result-object v0
    invoke-static {v0}, Ltrail/LosslessPreference;->add(Landroidx/preference/PreferenceScreen;)V
"""+s[i:]
p.write_text(s,encoding='utf8')

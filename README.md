# SpeedGuard — កម្មវិធីព្រមានល្បឿន (Android)

## មុខងារ
| មុខងារ | ឯកសារ |
|---|---|
| AI Camera ចាប់ស្លាកល្បឿន | `camera/SpeedSignAnalyzer.kt`, `ui/CameraPreview.kt` |
| GPS វាស់ល្បឿន | `location/LocationTracker.kt` |
| Map បង្ហាញទីតាំង | `ui/OsmMap.kt` |
| Speed Limit Warning | `SpeedViewModel.kt` (`UiState.overLimit`), `ui/MainScreen.kt` |
| Voice Alert | `voice/VoiceAlert.kt` |
| Trip History | `data/TripDatabase.kt`, `trip/TripRecorder.kt`, `ui/HistoryScreen.kt` |
| Offline AI | TFLite ដំណើរការលើទូរស័ព្ទ — មិនត្រូវការអ៊ីនធឺណិត |

## បច្ចេកវិទ្យា
Kotlin • Jetpack Compose • Android Location API (LocationManager) • CameraX • TensorFlow Lite Task Vision • OpenStreetMap (osmdroid) • Room

## របៀបដំណើរការ
1. បើក folder `SpeedGuard` ក្នុង Android Studio (Ladybug ឬថ្មីជាងនេះ) → Sync Gradle
2. ដាក់ model `speed_sign.tflite` ក្នុង `app/src/main/assets/`
3. Run លើទូរស័ព្ទពិត (Emulator គ្មាន GPS ល្បឿន ឬកាមេរ៉ាពិត)

## លំហូរទិន្នន័យ
```
CameraX frame ─► SpeedSignAnalyzer (TFLite) ─► onSignDetected(limit) ─┐
GPS (1s)      ─► LocationTracker ─► onLocation(speed, lat/lon) ───────┼─► SpeedViewModel ─► UiState ─► Compose UI
                                                                      │        │
                                             VoiceAlert ◄─ លើស limit ┘        └─► TripRecorder ─► Room (Trip History)
```

## ការបង្កើត AI Model (speed_sign.tflite)
គម្រោងនេះប្រើ `ObjectDetector` របស់ TFLite Task Library ដែលត្រូវការ model **object detection ដែលមាន metadata** (ឧ. EfficientDet-Lite ឬ SSD MobileNet)។
- **ទិន្នន័យ:** ថតរូបស្លាកល្បឿននៅកម្ពុជា (30, 40, 60, 80, 90...) ពីមុំ និងពន្លឺផ្សេងៗ ហើយ label ដោយឧបករណ៍ដូចជា LabelImg / Roboflow។ អាចបន្ថែមទិន្នន័យសាធារណៈ ដូចជា GTSDB ឬ Mapillary Traffic Sign Dataset។
- **បណ្តុះបណ្តាល:** MediaPipe Model Maker ឬ TFLite Model Maker (EfficientDet-Lite0) → export `.tflite` ជាមួយ labels។
- **ឈ្មោះ label:** ត្រូវមានលេខល្បឿន ដូចជា `speed_limit_60` (កូដអានលេខចេញពី label)។
- បើប្រើ YOLO ត្រូវបន្ថែម metadata ឬសរសេរ post-processing ផ្ទាល់ខ្លួន ព្រោះ output របស់ YOLO មិនត្រូវនឹង Task Library ដោយផ្ទាល់ទេ។

## ការកំណត់សំខាន់ៗ
- `UiState.TOLERANCE_KMH = 3` — អនុញ្ញាតលើស 3 km/h មុនព្រមាន
- `VoiceAlert.COOLDOWN_MS = 8000` — ព្រមានមិនញឹកជាងរៀងរាល់ 8 វិនាទី
- `SpeedSignAnalyzer`: score ≥ 0.6, វិភាគរៀងរាល់ 300ms, ត្រូវឃើញលេខដដែល 3 ដងទើបទទួលយក

## ចំណាំ
- **សំឡេងខ្មែរ:** ទូរស័ព្ទត្រូវមាន TTS ភាសាខ្មែរ (ឧ. Google TTS → ដំឡើងសំឡេង Khmer)។ បើគ្មាន វានិយាយជាអង់គ្លេស។
- **ផែនទី Offline:** osmdroid cache tile ដែលធ្លាប់មើលរួច។ ដើម្បីទុកតំបន់ទាំងមូល អាចប្រើ `CacheManager` របស់ osmdroid ឬឯកសារ MBTiles។ សូមគោរព tile usage policy របស់ OSM (សម្រាប់ app ដែលមានអ្នកប្រើច្រើន គួរប្រើ tile server ផ្ទាល់ខ្លួន)។
- **Background:** បច្ចុប្បន្ន GPS ដំណើរការតែពេល app បើកនៅខាងមុខ។ ដើម្បីតាមដានពេលបិទអេក្រង់ ត្រូវបន្ថែម Foreground Service (`foregroundServiceType="location"`)។
- **សុវត្ថិភាព:** ដាក់ទូរស័ព្ទលើ holder ឲ្យកាមេរ៉ាមើលទៅមុខ — កុំប្រើដៃកាន់ពេលបើកបរ។

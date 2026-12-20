# របៀប Build FOXZERING CLIENT ជា `.jar` នៅក្នុង VS Code (Windows)

ឯកសារនេះណែនាំការបង្កើតឯកសារ JAR ពី Source Code របស់ FOXZERING CLIENT។

## 1. តម្រូវការជាមុន

1. ដំឡើង **JDK 25** (មិនមែន JRE តែប៉ុណ្ណោះ)។
2. ដំឡើង Visual Studio Code។
3. នៅក្នុង VS Code ដំឡើង Extension **Extension Pack for Java**។
4. Extract ZIP របស់ Project ទៅ Folder មួយ ដូចជា `C:\Projects\foxzering-client`។

## 2. ពិនិត្យ Java

បើក VS Code ហើយជ្រើស **File → Open Folder...** ដើម្បីបើក Folder `foxzering-client`។ បន្ទាប់មកបើក Terminal → New Terminal។

នៅក្នុង CMD ឬ PowerShell វាយ៖

```bat
java -version
javac -version
```

ត្រូវប្រាកដថាលទ្ធផលបង្ហាញ Java/Javac 25។ បើមិនមែន សូមកំណត់ `JAVA_HOME` ឱ្យចង្អុលទៅ Folder JDK 25 ហើយបន្ថែម `%JAVA_HOME%\bin` ទៅក្នុង `Path` រួចបិទ និងបើក VS Code ឡើងវិញ។

## 3. Build JAR

បើ Terminal ជា **CMD** ប្រើ៖

```bat
gradlew.bat clean build
```

បើ Terminal ជា **PowerShell** ប្រើ៖

```powershell
.\gradlew.bat clean build
```

Gradle Wrapper នឹងទាញយក Gradle និង Dependency ដែលត្រូវការ ដូច្នេះត្រូវមាន Internet នៅពេល Build លើកដំបូង។ កុំបិទ Terminal មុនពេលដំណើរការចប់។

## 4. រកឯកសារ JAR

បន្ទាប់ពី Build ជោគជ័យ សូមចូលទៅ៖

```text
build\libs\
```

ជ្រើស JAR ដែលមានឈ្មោះប្រហាក់ប្រហែល៖

```text
foxzering-client-1.0.0.jar
```

កុំយកឯកសារដែលមាន `-sources` នៅក្នុងឈ្មោះ ព្រោះវាជា Source JAR មិនមែន Mod JAR សម្រាប់ដាក់លេងទេ។

## 5. ដំឡើងក្នុង Minecraft

1. បិទ Minecraft មុនសិន។
2. ចុច `Win + R` ហើយវាយ `%appdata%\.minecraft\mods`។
3. Copy `foxzering-client-1.0.0.jar` ទៅក្នុង Folder `mods`។
4. បើក Minecraft ដោយប្រើ Fabric Loader ដែលត្រូវនឹង Minecraft 26.3 និង Java 25។
5. ចូលក្នុងពិភពហ្គេម រួចចុច **Right Shift** ដើម្បីបើក FOXZERING CLIENT GUI។

## 6. កែ Code ហើយ Build ម្តងទៀត

ក្រោយពេលកែ Source Code រួច សូម Save ឯកសារទាំងអស់ ហើយរត់៖

```powershell
.\gradlew.bat clean build
```

បើ Build ជោគជ័យ សូមយក JAR ថ្មីពី `build\libs\` ហើយជំនួស JAR ចាស់នៅក្នុង `.minecraft\mods`។

## 7. ដោះស្រាយបញ្ហាទូទៅ

- **`JAVA_HOME` is not set / Java version incorrect**៖ កំណត់ `JAVA_HOME` ទៅ JDK 25 ហើយបើក Terminal ថ្មី។
- **Gradle download failed**៖ ពិនិត្យ Internet និងសាកល្បង Build ម្តងទៀត។
- **Dependency resolution failed**៖ ពិនិត្យ Internet និងកំណត់ Version ក្នុង `gradle.properties` ឱ្យត្រូវគ្នា។
- **Mod មិនបង្ហាញក្នុង Minecraft**៖ ពិនិត្យថាប្រើ Fabric Loader, Minecraft 26.3 និង Java 25 ត្រឹមត្រូវ ហើយដាក់ JAR ក្នុង Folder `.minecraft\mods`។
- **GUI មិនបើក**៖ ពិនិត្យថា Mod បាន Load ដោយជោគជ័យ និងសាកល្បងចុច Right Shift នៅក្នុងហ្គេម។

## សម្គាល់អំពីស្ថានភាព Project

Module ដែល GUI បង្ហាញថា “កំពុងរៀបចំ” គឺមិនទាន់មានមុខងារពេញលេញទេ។ បច្ចុប្បន្ន FPS Counter, Coordinates និង Direction HUD មាន logic ដំណើរការ។ ត្រូវ Build និង Test ជាមួយ Environment Minecraft 26.3 ពិតប្រាកដ មុននឹងចាត់ទុកថា Release រួចរាល់។

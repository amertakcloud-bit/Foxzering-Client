# មគ្គុទេ្ទសក៍ FOXZERING CLIENT (ភាសាខ្មែរ)

មគ្គុទេ្ទសក៍នេះពន្យល់ជាជំហានៗ អំពីរបៀប Build ឯកសារ `.jar` របស់ FOXZERING CLIENT សម្រាប់ **Minecraft Java 26.3** ដោយប្រើ **Windows** និង **Visual Studio Code**។

> **សំខាន់៖** Project នេះត្រូវបានសរសេរក្នុងបរិយាកាសដែលគ្មាន Internet ដូច្នេះវាមិនទាន់ត្រូវបាន Compile ជាមួយ Minecraft 26.3 ពិតប្រាកដនៅឡើយទេ។ ប្រសិនបើ Build បរាជ័យ សូមមើលផ្នែក [8. ដោះស្រាយបញ្ហា](#8-ដោះស្រាយបញ្ហា-troubleshooting) ហើយចម្លងសារ Error ទាំងស្រុងផ្ញើមកវិញ ដើម្បីកែតម្រូវ។


> **ចំណាំអំពី Icon (Remix Icon)៖** ពេល Build លើកដំបូង Gradle នឹងទាញយកកញ្ចប់ Remix Icon ផ្លូវការម្តង (ត្រូវការ Internet) ហើយបម្លែងទៅជា Texture ក្នុង JAR។ ហ្គេមមិនត្រូវការ Internet ទេ។ បើទាញយកបរាជ័យ Build នៅតែជោគជ័យ ប៉ុន្តែ GUI នឹងប្រើ Icon បម្រុងបែប Pixel ដូច្នេះសូម Build ម្តងទៀតពេលមាន Internet។
>
> **Light/Dark Mode៖** ចុចប៊ូតុងព្រះអាទិត្យ/ព្រះច័ន្ទនៅបាតរបារខាងឆ្វេងនៃម៉ឺនុយ។ **HUD៖** ម៉ឺនុយ → HUD → Open HUD Editor មានប៊ូតុង Auto-arrange និងការព្រមានពេល Element ត្រួតគ្នា។

---

## 1. អ្វីដែលត្រូវការ (Requirements)

| ឈ្មោះ | កំណែ | កំណត់សម្គាល់ |
|-------|-------|----------------|
| Java JDK | **25** | ត្រូវការ JDK (មិនមែនត្រឹមតែ JRE) |
| Visual Studio Code | កំណែថ្មី | កម្មវិធីសរសេរ Code |
| Extension Pack for Java | ចុងក្រោយ | Extension របស់ Microsoft សម្រាប់ VS Code |
| Project Template | `foxzering-client` | Folder ដែលអ្នកទទួលបាន (បន្ទាប់ពី Extract) |
| Gradle Wrapper | `gradlew.bat` | មានស្រាប់ក្នុង Project ហើយ មិនបាច់ដំឡើង Gradle ទេ |
| Internet | - | ត្រូវការនៅពេល Build លើកដំបូង ដើម្បីទាញយក Minecraft, Fabric Loom និង Fabric API |

កំណែដែលប្រើក្នុង Project (ពី Template) មានដូចខាងក្រោម៖

| Component | កំណែ |
|-----------|------|
| Minecraft | 26.3 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.170.0+26.3 |
| Fabric Loom | 1.20-SNAPSHOT |
| Gradle | 9.9.4 (តាម Wrapper) |

---

## 2. ដំឡើង និងពិនិត្យ Java

### 2.1 ពិនិត្យថាមាន Java រួចឬនៅ

បើក **Command Prompt** ឬ **PowerShell** ហើយវាយ៖

```bat
java -version
```

លទ្ធផលត្រូវបង្ហាញលេខកំណែ **25** (ឧទាហរណ៍ `openjdk version "25..."`)។ ប្រសិនបើបង្ហាញកំណែតូចជាងនេះ (ឧ. 17 ឬ 21) ឬមានសារថា `'java' is not recognized` អ្នកត្រូវដំឡើង JDK 25។

ពិនិត្យផងដែរថា Compiler មាន៖

```bat
javac -version
```

### 2.2 ដំឡើង JDK 25

1. ទាញយក **JDK 25** ពីអ្នកផលិតដែលអ្នកទុកចិត្ត (ឧទាហរណ៍ Eclipse Temurin ឬ Microsoft Build of OpenJDK) ជាប្រភេទ Windows x64 Installer (`.msi`)។
2. នៅពេលដំឡើង សូមបើកជម្រើសដែលនិយាយអំពី **"Set JAVA_HOME variable"** និង **"Add to PATH"** (ប្រសិនបើមាន)។
3. បិទ និងបើក Terminal ឡើងវិញ បន្ទាប់មកពិនិត្យម្តងទៀតដោយ `java -version`។

### 2.3 កំណត់ JAVA_HOME (ប្រសិនបើមិនទាន់មាន)

1. ចុចប៊ូតុង **Start** ហើយស្វែងរក **"Edit the system environment variables"**។
2. ចុច **Environment Variables...**។
3. ក្នុងផ្នែក **User variables** ចុច **New...**
   - Variable name: `JAVA_HOME`
   - Variable value: ទីតាំងដែលបានដំឡើង JDK (ឧទាហរណ៍ `C:\Program Files\Eclipse Adoptium\jdk-25...`)
4. ចុច **OK** ទាំងអស់។ បិទ VS Code ហើយបើកឡើងវិញ។

### 2.4 ពិនិត្យ JAVA_HOME និង PATH

នៅក្នុង **Command Prompt**៖

```bat
echo %JAVA_HOME%
where java
```

នៅក្នុង **PowerShell**៖

```powershell
$env:JAVA_HOME
Get-Command java
```

- `JAVA_HOME` ត្រូវបង្ហាញទីតាំង JDK 25។
- `where java` ឬ `Get-Command java` ត្រូវបង្ហាញផ្លូវដែលចង្អុលទៅ JDK 25។ ប្រសិនបើបង្ហាញ Java ចាស់ជាងមុនមុនគេ សូមយក Java ចាស់ចេញពី PATH ឬដាក់ JDK 25 ឱ្យនៅមុនគេ។

### 2.5 ពិនិត្យកំណែ Java ក្នុង VS Code Terminal

បើក Terminal ក្នុង VS Code (មើលជំហានទី 4) ហើយវាយ `java -version`។ ត្រូវបង្ហាញកំណែ 25។ ប្រសិនបើ Terminal នេះបង្ហាញកំណែផ្សេងពី Terminal ខាងក្រៅ សូមបិទ VS Code ទាំងស្រុង ហើយបើកឡើងវិញ។

---

## 3. បើក Project

1. រក File ZIP របស់ Project (ឧ. `foxzering-client.zip`)។
2. ចុចខាងស្តាំលើ ZIP ជ្រើស **Extract All...** ហើយ Extract ទៅកន្លែងដែលមិនមាន Space ឬអក្សរខ្មែរក្នុងផ្លូវ ឧទាហរណ៍ `C:\Dev\foxzering-client`។
3. បើក **Visual Studio Code**។
4. ចុច **File → Open Folder...** ហើយជ្រើស Folder `foxzering-client` (Folder ដែលមាន `build.gradle` នៅខាងក្នុងដោយផ្ទាល់)។
5. ប្រសិនបើ VS Code សួរ **"Do you trust the authors of the files in this folder?"** ចុច **Yes, I trust the authors**។
6. ដំឡើង **Extension Pack for Java** ប្រសិនបើ VS Code ស្នើ (ឬស្វែងរកវាក្នុងផ្ទាំង Extensions: `Ctrl+Shift+X`)។
7. រង់ចាំ Extension ដំណើរការ និង Import Gradle (មើលរង្វិលជុំវិញ ឬសារ "Importing Gradle project" នៅបាតខាងក្រោម)។ លើកដំបូងអាចចំណាយពេលច្រើននាទី។

### ពិនិត្យរចនាសម្ព័ន្ធ Project

នៅក្នុងផ្ទាំង **Explorer** អ្នកត្រូវឃើញ៖

```text
foxzering-client/
├── .github/
├── gradle/
├── src/
│   ├── main/        (entrypoint រួម និង resources)
│   └── client/      (កូដទាំងអស់របស់ Client)
├── build.gradle
├── gradle.properties
├── settings.gradle
├── gradlew
├── gradlew.bat
├── README.md
├── TUTORIAL.md
└── LICENSE
```

---

## 4. បើក Terminal ក្នុង VS Code

1. នៅម៉ឺនុយខាងលើ ចុច **Terminal**។
2. ចុច **New Terminal** (ឬចុច ``Ctrl+Shift+` ``)។
3. Terminal នឹងបើកនៅបាតអេក្រង់។ ចុចព្រួញក្បែរសញ្ញា `+` ហើយជ្រើស **Command Prompt** ឬ **PowerShell** តាមចិត្ត។
4. ពិនិត្យ Folder បច្ចុប្បន្ន៖

   Command Prompt៖

   ```bat
   cd
   ```

   PowerShell៖

   ```powershell
   pwd
   ```

   ផ្លូវត្រូវបញ្ចប់ដោយ `foxzering-client`។ ប្រសិនបើមិនត្រូវ សូមចូលទៅ Folder នោះ ឧទាហរណ៍៖

   ```bat
   cd C:\Dev\foxzering-client
   ```

5. បញ្ជាក់ថាឃើញ File `gradlew.bat` ក្នុង Folder នេះ៖

   ```bat
   dir gradlew.bat
   ```

---

## 5. Build JAR

### Command Prompt (CMD)

```bat
gradlew.bat clean build
```

### PowerShell

```powershell
.\gradlew.bat clean build
```

### អ្វីដែលនឹងកើតឡើង

- លើកដំបូង Gradle នឹងទាញយក Gradle, Minecraft, Fabric Loom, Fabric API និង Library ផ្សេងៗ។ **សូមរង់ចាំ** វាអាចចំណាយពេល 5 ដល់ 20 នាទី តាមល្បឿន Internet។ កុំបិទ Terminal។
- នៅពេលជោគជ័យ អ្នកនឹងឃើញអក្សរ៖

```text
BUILD SUCCESSFUL in ...
```

- ប្រសិនបើឃើញ `BUILD FAILED` សូមមើលផ្នែកទី 8។ សារ Error ដែលសំខាន់បំផុតជាធម្មតាមានទម្រង់ `error: ...` ជាមួយឈ្មោះ File និងលេខបន្ទាត់។

---

## 6. រកឃើញ JAR

បន្ទាប់ពី `BUILD SUCCESSFUL` ឯកសារស្ថិតនៅក្នុង៖

```text
build/libs/
```

បើកដោយ Command Prompt៖

```bat
dir build\libs
```

ឬ PowerShell៖

```powershell
Get-ChildItem build\libs
```

អ្នកនឹងឃើញ File ពីរ (ឈ្មោះអាស្រ័យលើ `version` ក្នុង `gradle.properties` ដែលបច្ចុប្បន្នជា `1.0.0`)៖

| File | ការពន្យល់ | ត្រូវដាក់ក្នុង Minecraft? |
|------|------------|----------------------------|
| `foxzering-client-1.0.0.jar` | JAR ធម្មតា (Mod ដែលអាចប្រើបាន) | **បាទ/ចាស** |
| `foxzering-client-1.0.0-sources.jar` | JAR កូដប្រភព (Source) សម្រាប់អ្នកអភិវឌ្ឍ | **ទេ** |

ដូច្នេះប្រើតែ File ដែលមិនមានពាក្យ `-sources` ប៉ុណ្ណោះ។

ពិនិត្យខ្លឹមសារ JAR (ជម្រើស)៖ JAR គឺជា File ZIP ប្រភេទពិសេស អ្នកអាចបើកមើលដោយ 7-Zip។ ក្នុងនោះត្រូវមាន `fabric.mod.json`, Folder `com/foxzeringc/...` (ឯកសារ `.class`) និង `assets/foxzering-client/` (lang និង icon)។

---

## 7. ដំឡើងទៅក្នុង Minecraft

1. ដំឡើង **Fabric Loader** សម្រាប់ Minecraft 26.3 តាម Fabric Installer (ពី fabricmc.net) ដែលនឹងបង្កើត Profile ក្នុង Minecraft Launcher។
2. ទាញយក **Fabric API** កំណែ `0.170.0+26.3` (ឬកំណែដែលត្រូវនឹង 26.3) ហើយរក្សាទុក។
3. បើក Folder Mods៖
   - ចុច `Win + R` វាយ `%appdata%\.minecraft\mods` ហើយចុច Enter។
   - ប្រសិនបើគ្មាន Folder `mods` សូមបង្កើតវាថ្មី។
4. ចម្លង File ពីរទៅក្នុង Folder `mods`៖
   - `foxzering-client-1.0.0.jar` (ពី `build/libs/`)
   - JAR របស់ **Fabric API**
5. បើក **Minecraft Launcher** ជ្រើស Profile **Fabric** (កំណែ 26.3) ហើយចុច **Play**។
6. នៅក្នុងហ្គេម ចុច **Right Shift** ដើម្បីបើកម៉ឺនុយ FOXZERING (អាចបើកបានពី Title Screen និង Pause Menu ផងដែរ)។ អ្នកអាចប្តូរ Key នេះក្នុង **Settings → Keybinds**។

Configuration ត្រូវបានរក្សាទុកក្នុង៖

```text
%appdata%\.minecraft\config\foxzering\
```

---

## 8. ដោះស្រាយបញ្ហា (Troubleshooting)

| បញ្ហា | សញ្ញាសំគាល់ | មូលហេតុ | ដំណោះស្រាយ |
|-------|-------------|-----------|---------------|
| Java Version Error | `Unsupported class file major version`, `invalid source release: 25`, `Java 25 required` | ប្រើ Java ទាបជាង 25 | ដំឡើង JDK 25, កំណត់ `JAVA_HOME`, បិទ-បើក VS Code, ពិនិត្យ `java -version` |
| Gradle Build Failed | `BUILD FAILED`, `Execution failed for task ':compileClientJava'` | កំហុសក្នុង Code ឬ API របស់ Minecraft ផ្លាស់ប្តូរ | រំកិល Terminal ឡើងលើ រក `error:` ដំបូង ចម្លងសារទាំងមូល (ឈ្មោះ File បន្ទាត់ និង Symbol) ផ្ញើមកវិញដើម្បីកែ |
| Dependency Resolution Error | `Could not resolve ...`, `Could not GET ...` | គ្មាន Internet, Firewall/VPN ឬ Server ដាច់ | ពិនិត្យ Internet, បិទ VPN/Proxy បណ្តោះអាសន្ន, រត់ម្តងទៀត។ បើនៅតែមានបញ្ហា សាកល្បង `gradlew.bat --refresh-dependencies clean build` |
| Fabric API Error | ហ្គេមបង្ហាញ `Mod 'fabric-api' is required` ឬ Crash ពេលចាប់ផ្តើម | មិនបានដាក់ Fabric API ឬកំណែខុស | ដាក់ Fabric API ដែលត្រូវនឹង 26.3 ក្នុង `mods` |
| Missing Mod | Fabric Loader បង្ហាញ `Incompatible mod set` / `requires ... of fabricloader` | ខ្វះ Mod ឬ Loader ទាបពេក | ដំឡើង Fabric Loader 0.20.1 ឬថ្មីជាងតាម Installer |
| Invalid Mod Metadata | `Mod resolution failed`, `fabric.mod.json` error, ឬ Mod មិនលេចឡើង | ដាក់ `-sources.jar` ឬ File មិនពេញលេញ ឬ Minecraft កំណែខុស | ដាក់តែ JAR ធម្មតា ហើយប្រើ Minecraft 26.3។ ពិនិត្យ `fabric.mod.json` ក្នុង JAR |
| Minecraft Crash | `Game crashed`/`Crash report` | កំហុស Runtime ឬ API ផ្លាស់ប្តូរ | បើក `%appdata%\.minecraft\crash-reports\`, ចម្លងផ្នែក `Description` និង `Stacktrace` (បន្ទាត់មាន `foxzeringc`) ផ្ញើមកវិញ |
| Config ខូច | សារ "Corrupt file ... replaced by defaults" | File JSON ខុសទម្រង់ | Client ចម្លង File ខូចទៅជា `*.corrupt` ហើយប្រើតម្លៃលំនាំដើម អ្នកអាចកែ File ចាស់ដោយដៃ |
| Gradle ជាប់ / យឺតខ្លាំង | ជាប់ជាយូរគ្មានលទ្ធផល | កំពុងទាញយក Minecraft លើកដំបូង | រង់ចាំ។ ប្រសិនបើ >30 នាទី ចុច `Ctrl+C` ហើយរត់ម្តងទៀត |

### របៀបផ្ញើ Error មកវិញឱ្យមានប្រសិទ្ធភាព

1. រត់ `gradlew.bat clean build > build-log.txt 2>&1` (Command Prompt) ដើម្បីរក្សាទុកទាំងអស់ក្នុង File។
2. ចម្លងខ្លឹមសារ `build-log.txt` (ឬយ៉ាងហោចណាស់ 40 បន្ទាត់ដំបូងដែលមាន `error:`) មកវិញ។

---

## 9. Build ម្តងទៀតបន្ទាប់ពីកែ Code

1. កែ File ក្នុង VS Code ហើយចុច `Ctrl+S` ដើម្បីរក្សាទុក។
2. ក្នុង Terminal រត់ម្តងទៀត៖

   ```bat
   gradlew.bat clean build
   ```

   ឬ PowerShell៖

   ```powershell
   .\gradlew.bat clean build
   ```

   លើកក្រោយៗនឹងលឿនជាងមុន ព្រោះ Gradle រក្សាទុក Cache។
3. បិទ Minecraft ជាមុនសិន ហើយជំនួស JAR ចាស់ក្នុង `mods` ដោយ JAR ថ្មី (លុប JAR កំណែចាស់ចេញ កុំឱ្យមានពីរ)។
4. បើក Minecraft ឡើងវិញ។

ប្រសិនបើអ្នកប្តូរលេខ `version` ក្នុង `gradle.properties` ឈ្មោះ JAR នឹងប្តូរតាម។

---

## 10. លទ្ធផល (Output)

- JAR ដែលត្រូវប្រើស្ថិតនៅ៖ `build/libs/foxzering-client-<version>.jar`
- មិនត្រូវប្តូរ ZIP ទៅជា JAR ដោយដៃទេ។ JAR ត្រូវតែបង្កើតដោយ Gradle។
- ម៉ឺនុយបើកដោយ **Right Shift** ។ មុខងារទាំងអស់ (HUD, PvP, Combat, Visuals, Movement, Tools, Settings) ស្ថិតក្នុងម៉ឺនុយនោះ។

### ការគ្រប់គ្រង HUD យ៉ាងលឿន

| សកម្មភាព | របៀប |
|-----------|--------|
| បើក HUD Editor | ម៉ឺនុយ → **HUD** → **Open HUD Editor** |
| រំកិល Element | ចុចសន្លឹកកណ្តុរឆ្វេងជាប់ ហើយអូស |
| ប្តូរទំហំ | រមូរកង់កណ្តុរលើ Element ឬប្រើ Slider **Scale** |
| បិទ/បើក Element | ចុចកណ្តុរស្តាំលើ Element ឬប្រើ Switch ក្នុង Panel |
| រំកិលម្តងមួយភីកសែល | ព្រួញក្តារចុច (Arrow keys) |
| រក្សាទុក | ប៊ូតុង **Save** (ក៏រក្សាទុកស្វ័យប្រវត្តិដែរ) |
| កំណត់ឡើងវិញ | **Reset element** ឬ **Reset all positions** |

# Developer Setup Guide: CAS

This is the first-week setup for every developer on the Computerized Accounting System (framework 3.11 #12; repo map 3.28 #7).

It covers:
- **what** to install;
- **why** the project needs it;
- **how** to install it on **Windows (PowerShell)** and **Ubuntu**;
- **how to check** it worked.

Read `CLAUDE.md` and `REPO-MAP.md` next.

> **Verification status (2026-11-16)**
> - **Windows:** every required step was run and checked on the project owner's machine (Windows 11, PowerShell 5.1).
> - **`toolchains.xml` snippets:** both were executed in a sandbox folder.
>   - PowerShell: the file is written with no BOM, and a real Maven build used it successfully.
>   - Ubuntu (WSL): the file is well-formed, and the re-run guard prevents overwriting.
> - **Ubuntu installs:** the commands follow each vendor's documented method. On Ubuntu 26.04 LTS (WSL) it was confirmed that the Adoptium repository serves `temurin-21-jdk` for this release. The installs themselves were **not** run end to end on Ubuntu (no sudo access). If something differs, fix this file in a PR.

---

## 1. Summary

| Tool | Needed | Why the project needs it | Version |
|---|---|---|---|
| **Git** | Required | Version control. Every change, evidence record and checkpoint is tied to a commit (COMMON_STANDARDS §3) | any recent 2.x |
| **JDK 21 (Eclipse Temurin)** | Required | The project targets Java 21 LTS. Maven must also *run* on 21, or the code formatter crashes (ISS-009) | 21.0.x |
| **Maven** | Nothing to install | The repo ships the **Maven Wrapper** (`mvnw`), which downloads the exact pinned Maven 3.9.16 and verifies its checksum | 3.9.16 (pinned) |
| **`~/.m2/toolchains.xml`** | Required (a file, not a program) | Tells Maven where JDK 21 is. The build **refuses to compile** without it | — |
| **IDE: IntelliJ IDEA Community *or* VS Code** | Required (pick one) | Editing, refactoring (files move via IDE refactor, 3.28 #5), debugging | latest |
| **Gluon Scene Builder** | Required for screen work | Screens are FXML-first and edited visually (3.29) | latest |
| PostgreSQL | Later | Production database (3.15). **Not used in phase 1 yet**; tests use H2 | decided by the stack matrix (3.92) |
| GitHub CLI | Later | Pull requests and issues, once the GitHub repo exists (PROP-0001 P4) | latest |
| Docker | Later | Staging and deployment (3.12) | — |
| Claude Code | Optional | AI pair-programming; the repo includes `CLAUDE.md` and project skills | latest |
| Python 3.12 | Optional | Only for testing the Claude skills (PROP-0001 P9; trigger evals in `docs/evidence/skill-trigger-evals/`) | 3.12 |

You need about **2 GB** free disk space. On Windows, some installs need **administrator** rights; on Ubuntu, `sudo`.

---

## 2. Required tools

### 2.1 Git
**Why:** the project's history is its audit trail. Builds and test results only count as evidence when they're tied to a commit. Line endings are handled by the repo's `.gitattributes`, so no special Git settings are needed.

**Windows (PowerShell):**
```powershell
winget install --id Git.Git -e
```

**Ubuntu:**
```bash
sudo apt update
sudo apt install -y git
```

**Both: set your identity** (commits carry it):
```bash
git config --global user.name  "Your Name"
git config --global user.email "you@example.com"
```

**Check:** `git --version` prints `git version 2.x`.

---

### 2.2 JDK 21 (Eclipse Temurin)
**Why:**
- The code is compiled for **Java 21** (`maven.compiler.release=21`).
- **Maven itself must also run on Java 21.** The Spotless formatter fails with `NoSuchMethodError` on newer JDKs such as 25 (ISS-009).
- Temurin is the free, TCK-tested OpenJDK build the project standardised on.

**Windows (PowerShell, run as Administrator).** Open the Start menu, right-click *Windows PowerShell*, and choose *Run as administrator*. Running it there means the install's security prompt appears in front of you.
```powershell
# Installs only the JDK files: no PATH change, no machine-wide JAVA_HOME
winget install --id EclipseAdoptium.Temurin.21.JDK -e --override "/quiet ADDLOCAL=FeatureMain"
```
Then, in a **normal** (non-admin) PowerShell, point your user `JAVA_HOME` at it:
```powershell
$jdk = (Get-ChildItem 'C:\Program Files\Eclipse Adoptium' -Directory -Filter 'jdk-21*' |
        Sort-Object Name -Descending | Select-Object -First 1).FullName
[Environment]::SetEnvironmentVariable('JAVA_HOME', $jdk, 'User')
"JAVA_HOME set to $jdk"
```
**Close and reopen every terminal and your IDE.** Windows only gives new environment variables to programs started *afterwards*.

> If Java 21 should also be your default `java` command (you have no other Java), you can install with the defaults instead, which also adds Temurin to PATH:
> `winget install --id EclipseAdoptium.Temurin.21.JDK -e`

**Ubuntu**, from Adoptium's official APT repository:
```bash
sudo apt update
sudo apt install -y wget gpg
wget -qO - https://packages.adoptium.net/artifactory/api/gpg/key/public \
  | gpg --dearmor | sudo tee /etc/apt/trusted.gpg.d/adoptium.gpg > /dev/null
echo "deb https://packages.adoptium.net/artifactory/deb $(awk -F= '/^VERSION_CODENAME/{print $2}' /etc/os-release) main" \
  | sudo tee /etc/apt/sources.list.d/adoptium.list
sudo apt update
sudo apt install -y temurin-21-jdk

# JAVA_HOME (amd64; on ARM use temurin-21-jdk-arm64)
echo 'export JAVA_HOME=/usr/lib/jvm/temurin-21-jdk-amd64' >> ~/.bashrc
source ~/.bashrc
```

**Check, in a new terminal:**
- Windows:
  ```powershell
  & "$env:JAVA_HOME\bin\java" -version
  ```
- Ubuntu:
  ```bash
  "$JAVA_HOME/bin/java" -version
  ```

Both should print `openjdk version "21.0.x" … Temurin`.

---

### 2.3 Maven (via the wrapper) and the toolchains file
**Why:**
- **Don't install Maven.** The repo includes the **Maven Wrapper** (`cas-desktop/mvnw` and `mvnw.cmd`). On first use it downloads **exactly Maven 3.9.16** and checks its SHA-256, so every developer and CI run uses the same Maven.
- The build uses **Maven toolchains** to compile and test on JDK 21, whatever Java runs Maven. Each machine needs a `toolchains.xml` saying where JDK 21 is. Without it the build stops with *"Cannot find matching toolchain"*.

**Windows (PowerShell).** This creates the file only if it doesn't exist. If you already have one, add the `<toolchain>` block by hand.
```powershell
$file = "$HOME\.m2\toolchains.xml"
if (Test-Path $file) { "toolchains.xml already exists - add the JDK 21 block manually" } else {
  New-Item -ItemType Directory -Force "$HOME\.m2" | Out-Null
  $xml = @"
<?xml version="1.0" encoding="UTF-8"?>
<toolchains>
  <toolchain>
    <type>jdk</type>
    <provides>
      <version>21</version>
      <vendor>temurin</vendor>
    </provides>
    <configuration>
      <jdkHome>$env:JAVA_HOME</jdkHome>
    </configuration>
  </toolchain>
</toolchains>
"@
  [IO.File]::WriteAllText($file, $xml)   # UTF-8 without BOM: Maven's XML reader rejects a BOM
  "Created $file"
}
```

**Ubuntu:**
```bash
mkdir -p ~/.m2
if [ -f ~/.m2/toolchains.xml ]; then
  echo "toolchains.xml already exists - add the JDK 21 block manually"
else
cat > ~/.m2/toolchains.xml <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<toolchains>
  <toolchain>
    <type>jdk</type>
    <provides>
      <version>21</version>
      <vendor>temurin</vendor>
    </provides>
    <configuration>
      <jdkHome>${JAVA_HOME}</jdkHome>
    </configuration>
  </toolchain>
</toolchains>
EOF
echo "Created ~/.m2/toolchains.xml"
fi
```

**Check:** see section 3. `mvnw -v` must report Java 21.

---

### 2.4 IDE: IntelliJ IDEA Community *or* VS Code
**Why:** you need a Java IDE with Maven support. Files must be moved and renamed with the IDE's refactoring, never by drag-and-drop, so references stay correct (3.28 #5). Open the project through `cas-desktop/pom.xml`. Set the project SDK to JDK 21.

**IntelliJ IDEA Community:**
- Windows (PowerShell):
  ```powershell
  winget install --id JetBrains.IntelliJIDEA.Community -e
  ```
- Ubuntu:
  ```bash
  sudo snap install intellij-idea-community --classic
  ```

**VS Code:** install VS Code, then the Java Extension Pack (`code --install-extension …`).
- Windows (PowerShell):
  ```powershell
  winget install --id Microsoft.VisualStudioCode -e
  code --install-extension vscjava.vscode-java-pack
  ```
- Ubuntu:
  ```bash
  sudo snap install code --classic
  code --install-extension vscjava.vscode-java-pack
  ```

---

### 2.5 Gluon Scene Builder
**Why:** every screen is an FXML file, designed visually and kept editable in Scene Builder (3.29, "FXML-first"). Java code never builds screens by hand, except genuinely dynamic parts.

**Windows (PowerShell):**
```powershell
winget install --id Gluon.SceneBuilder -e
```

**Ubuntu:** download the `.deb` from <https://gluonhq.com/products/scene-builder/>, then:
```bash
sudo apt install ./SceneBuilder-*.deb     # use the downloaded file's actual name
```

Then link it in your IDE:
- **IntelliJ:** Settings → Languages & Frameworks → JavaFX → path to Scene Builder.
- **VS Code:** right-click an `.fxml` file → Open in Scene Builder (JavaFX extension).

---

## 3. Get the code and run the first build

**Get the repository.** The shared remote doesn't exist yet: creating the GitHub repo is still pending under PROP-0001 P4. Until then, get a copy of the repository from the project owner.

Once a remote exists:
```bash
git clone <repo-url> cas && cd cas
```

**First build.** Run it from the `cas-desktop/` folder, in a **new** terminal (so `JAVA_HOME` is loaded).

**Windows (PowerShell):**
```powershell
cd cas-desktop
.\mvnw.cmd -v            # Maven 3.9.16, Java 21
.\mvnw.cmd compile
.\mvnw.cmd spotless:check
.\mvnw.cmd test
```

**Ubuntu:**
```bash
cd cas-desktop
./mvnw -v
./mvnw compile
./mvnw spotless:check
./mvnw test
```

**What to expect today.** These are the honest current results, from profile §7 on 2026-11-16.

| Command | Result you should see | Meaning |
|---|---|---|
| `mvnw -v` | Maven 3.9.16, **Java version: 21.0.x** | Setup correct. If it shows 25 or another version, see section 5 |
| `compile` | **BUILD SUCCESS**, "Compiling 4 source files … release 21" | Toolchain works |
| `spotless:check` | **BUILD FAILURE: format violations** in 4 files | **Expected for now.** The starter code isn't formatted yet (ISS-005, fixed by the starter-code work). It's a real result, not a setup problem. A `NoSuchMethodError` *is* a setup problem: see section 5 |
| `test` | "No tests to run", BUILD SUCCESS | Report this as **NOT_RUN**, not PASS. There are no tests yet |

**Running the desktop app:** `mvnw javafx:run`.
- This hasn't been verified yet, and it will most likely **fail to load the screen**. `JournalEntryView.fxml` uses `GridPane` without importing it (ISS-013).
- On Ubuntu under WSL, GUI apps need Windows 11's WSLg. On a server without a desktop, JavaFX windows can't open.

### 3.1 The server side (not built yet)
Under **ADR-0002** the CAS is desktop clients plus a **central Quarkus server**. The server owns the business rules, posting, numbering, permissions and audit, and it's the only component that talks to PostgreSQL. Its code doesn't exist yet:
- The first server code arrives with the **walking skeleton** (WI-0010 in `docs/continuity/work-items.md`), in `platform/cas-core-server` and `apps/cas-server-app` (`REPO-MAP.md`).
- **There is nothing to build or run on the server side today.** Don't install Quarkus tooling for it yet.
- When the walking skeleton lands, this section gains:
  - the server build and run commands (expected to be the same Maven Wrapper, run from the repo root);
  - the local database setup;
  - how to point a desktop client at a local server.

  Those steps will be written from what is actually run then, not predicted now.
- The Quarkus version will be fixed by the stack compatibility matrix (3.92). Until then the profile records it as UNKNOWN (`docs/project-profile.md` §3).

---

## 4. Later-phase tools (install when the project reaches them)

| Tool | When | Windows (PowerShell) | Ubuntu |
|---|---|---|---|
| PostgreSQL | When the database layer starts. The project's PostgreSQL version is **not decided yet** (stack compatibility matrix, 3.92), so ask before installing | `winget install --id PostgreSQL.PostgreSQL.<major> -e` (e.g. `.17`, `.18`) | `sudo apt install -y postgresql` (Ubuntu's version), or the PGDG repo for a specific major |
| GitHub CLI | When the GitHub repo exists | `winget install --id GitHub.cli -e` | per <https://github.com/cli/cli/blob/trunk/docs/install_linux.md> |
| Docker | Staging and deployment (3.12) | Docker Desktop | Docker Engine per <https://docs.docker.com/engine/install/ubuntu/> |
| Claude Code (optional) | Any time | see <https://docs.claude.com/en/docs/claude-code/setup> | same |
| Python 3.12 (optional) | Only to test the project's Claude skills | `winget install --id Python.Python.3.12 -e`, then `python -m pip install --user pyyaml`, and set `$env:PYTHONUTF8 = "1"` before running the skill tools (see section 5) | `sudo apt install -y python3 python3-yaml` |

---

## 5. Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| `mvnw -v` shows **Java 25** (or not 21) | `JAVA_HOME` isn't set, or the terminal was opened before you set it | Reopen the terminal/IDE; check `echo $env:JAVA_HOME` (PowerShell) or `echo $JAVA_HOME` (Ubuntu) |
| `spotless:check` fails with **`NoSuchMethodError … DeferredDiagnosticHandler.getDiagnostics`** | Maven is running on JDK 25 (ISS-009) | Make `JAVA_HOME` point to JDK 21 (as above) |
| **"Cannot find matching toolchain definitions"** | `~/.m2/toolchains.xml` missing or pointing at the wrong folder | Redo section 2.3; check the `<jdkHome>` folder exists |
| `toolchains.xml` error **"only whitespace content allowed before start tag"** | The file was saved with a UTF-8 BOM (e.g. `Set-Content -Encoding utf8` on PowerShell 5.1) | Recreate it with the section 2.3 command, which writes no BOM |
| Ubuntu: **`./mvnw: Permission denied`** | Executable bit missing on the wrapper script | Fixed in the repo; on an older copy run `chmod +x mvnw` |
| winget: **"Another installation is already in progress" (1618)** | An earlier installer is still waiting at its admin prompt | Answer that prompt ("No"), then rerun the install in an admin PowerShell |
| Skill tools (Python): **`UnicodeDecodeError: 'charmap' codec can't decode byte …`** | On Windows, Python reads files as cp1252 by default, but the skill files are UTF-8 | Set `$env:PYTHONUTF8 = "1"` in that PowerShell session first. Ubuntu already defaults to UTF-8 |
| Skill tools (Python): **`ModuleNotFoundError: No module named 'yaml'`** | PyYAML not installed | `python -m pip install --user pyyaml` |
| Windows: typing `python` (often in **Git Bash**) prints **"Python was not found; run without arguments to install from the Microsoft Store"** | Windows' "App execution alias" for `python` shadows the real install, or the shell's PATH lacks Python (seen 2026-11-20 in Git Bash) | Use the launcher: `py -3.12 …`, or the full path `"$env:LOCALAPPDATA\Programs\Python\Python312\python.exe"` (PowerShell) / `"/c/Users/<you>/AppData/Local/Programs/Python/Python312/python.exe"` (Git Bash). Optionally turn off the `python.exe` alias under Settings → Apps → Advanced app settings → App execution aliases |
| Admin prompt never appears | It opened behind other windows, or the installer was started from a non-interactive shell | Run the install yourself in an **admin PowerShell** (section 2.2) |

---

## 6. Keeping this guide true
- This guide is part of the repo map (3.28). Change it **in the same PR** as any change to the toolchain: JDK, Maven pin, plugins or new required tools.
- Record what you verified, and on which OS, in the status note at the top.
- Tool versions are governed by the stack compatibility matrix (3.92) and `docs/project-profile.md` §3. This guide follows them; it doesn't decide them.

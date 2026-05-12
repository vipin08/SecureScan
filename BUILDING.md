# Building
SecureScan is built with [Gradle], the following sections explain how to use it to build and run SecureScan.
The Gradle tasks are expected to be executed with the provided [Gradle Wrapper].

## IDEs
The following page provides in depth guides on how to import, build, and run SecureScan (core and add-ons) with commonly used IDEs:
https://www.SecureScanroxy.org/docs/developer/

## Run SecureScan
To run SecureScan directly from the source run the task `:SecureScan:run`. It will use any add-ons available in the [SecureScan/src/main/dist/plugin/] directory.

**NOTE:** No add-on is included in the repository, they need to be built/copied separately into the `plugin` directory.

### Tests
To execute the tests run the task `:SecureScan:test`.

## Distributions
The distributions bundle SecureScan and its dependencies, all necessary to run SecureScan standalone. By default the distributions of development
versions (SNAPSHOT) bundle the add-ons present in the dist `plugin` directory, main versions (non-SNAPSHOT) bundle a [predefined
list of add-ons] (downloaded automatically when the distribution is built).

The distributions are built into `SecureScan/build/distributions/`.

### Daily
A zip package with a day stamped version, does not target any specific OS, it bundles all add-ons present in the `plugin` directory always.

To build it run the task `:SecureScan:distDaily`.

(This distribution is built by default, it is a dependency of `assemble` task.)

### Weekly
A zip package with a day stamped version, does not target any specific OS, it bundles only [weekly add-ons] (built automatically from
source when the distribution is built).
This distribution is used for weekly releases.

To build it run the task `:SecureScan:distWeekly`.

The build also provides the task `:SecureScan:copyWeeklyAddOns` which builds and copies the weekly add-ons into the plugin directory,
using existing repositories in the file system at the same level as SecureScanroxy.

### Cross Platform
A zip package, does not target any specific OS.

To build it run the task `:SecureScan:distCrossplatform`.

### Core
Same as cross platform distribution but with just the essential add-ons, making the distribution smaller.

To build it run the task `:SecureScan:distCore`.

### Linux
A tar.gz package, the macOS/Windows specific add-ons are excluded from this distribution.

To build it run the task `:SecureScan:distLinux`.

### macOS
A dmg bundling SecureScan, its dependencies, and a JRE. The Linux/Windows specific add-ons are excluded from this distribution.

To build the macOS distributions run the tasks `:SecureScan:distMac` and `:SecureScan:distMacArm64`, for the architectures `x64` and `aarch64` respectively.

**NOTE:** Needs to be executed on macOS, it requires `hdiutil`.

## Installers
The installers for Linux and Windows are built with [install4j]. The Windows executable is built with the [launch4j], invoked with Gradle plugin [gradle-launch4j].

To build the installers run the task `:SecureScan:installers`.

Once the build is finished the installers will be located in the directory `SecureScan/build/install4j/`.

**NOTE:** The following properties must be defined (e.g. in file `GRADLE_HOME/gradle.properties` ) to successfully and properly build the installers:
 - `install4jHomeDir` - install4j installation directory;
 - `install4jLicense` - install4j license key.

[Gradle]: https://gradle.org/
[Gradle Wrapper]: https://docs.gradle.org/current/userguide/gradle_wrapper.html
[SecureScan/src/main/dist/plugin/]: SecureScan/src/main/dist/plugin/
[predefined list of add-ons]: SecureScan/src/main/add-ons.txt
[weekly add-ons]: SecureScan/src/main/weekly-add-ons.json
[install4j]: https://www.ej-technologies.com/products/install4j/overview.html
[launch4j]: http://launch4j.sourceforge.net/
[gradle-launch4j]: https://github.com/TheBoegl/gradle-launch4j





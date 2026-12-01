# CI and the self-hosted runner

One workflow, `.github/workflows/ci.yml`, runs on pushes to `main` and on pull requests. It
builds and tests each part of the tree only when something that part depends on changed.

| Job | Runs when these change | What it does |
|-----|------------------------|--------------|
| What changed | always | Lists the changed files and decides which of the three jobs below are needed |
| Shared   | `shared/`, or anything common | Shared tests on the Android host and the iOS simulator, ktlint, detekt, Android Lint |
| Android  | `android/`, or anything common | Builds the app; unit tests, ktlint, detekt and Android Lint in every module |
| iOS      | `ios/`, or anything common | Swift formatting, generates the Xcode project, unit and UI tests, Release build |
| CI gate  | always | Passes if every job that ran succeeded |

"Anything common" is `shared/`, `build-logic/`, `gradle/`, `config/`, `.editorconfig` and the
workflow itself.

## Merging to main

A ruleset on `main` requires one status, **CI gate**. It is the only one to require: a job that
is skipped reports no status of its own, so requiring the three build jobs directly would leave
a pull request that touches only the docs waiting for ever. The gate fails if any job that ran
failed or was cancelled, and passes when the jobs that were not needed were skipped.

Pull requests from this repository run their build jobs on the self-hosted Mac, so nothing can
merge while that runner is offline. "What changed" and "CI gate" run on GitHub's runners.

## Which machine runs a job

This is a public repository, and a self-hosted runner executes whatever code the workflow
checks out. So:

- **Pushes, and pull requests from branches in this repository,** run on the self-hosted Mac
  (labels `self-hosted`, `macOS`, `ARM64`). Only people with write access can create these.
- **Pull requests from forks** run on GitHub-hosted runners. They never reach the Mac.

The `runs-on` expression at the top of each workflow makes that choice. Do not replace it with
a plain `self-hosted`. The repository is also set to require a maintainer's approval before any
workflow runs for an outside contributor (Settings > Actions > General).

If no self-hosted runner is online, trusted jobs wait in the queue until one is.

## Setting up a runner

On an Apple silicon Mac with the tools from the README installed:

1. In the repository on GitHub, go to Settings > Actions > Runners > New self-hosted runner,
   choose macOS / ARM64, and follow the download and `./config.sh` steps it shows. Accept the
   default labels. The registration token on that page is a secret and expires in an hour.
2. Tell the runner where the Android SDK is. Jobs do not load your shell profile. In the
   runner's directory:

       echo "ANDROID_HOME=$HOME/Library/Android/sdk" >> .env

3. Start it. Either run it in a terminal when you want CI to run:

       ./run.sh

   or install it as a background service that starts at login:

       ./svc.sh install && ./svc.sh start

The runner needs Xcode with an iOS simulator runtime, the Android SDK, and xcodegen. The
workflows install their own JDK.

## Removing a runner

    ./svc.sh stop && ./svc.sh uninstall     # if installed as a service
    ./config.sh remove --token <token from the Runners settings page>

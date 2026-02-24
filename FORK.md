# Fork Maintenance Notes

## What this fork adds

`!pragma horizontalForkLevel N` — controls at which WBS tree depth the layout
switches from vertical stems to horizontal forks (default `1` = stock behavior).

**Modified files** (all under `src/main/java/net/sourceforge/plantuml/`):

- `skin/PragmaKey.java` — new enum entry `HORIZONTAL_FORK_LEVEL`
- `wbs/WBSDiagram.java` — reads the pragma, passes value to `Fork` and `WElement`
- `wbs/WElement.java` — `createElement()` uses `forkLevel` for direction logic
- `wbs/Fork.java` — vertical stem chain + horizontal fork rendering

## Syncing with upstream PlantUML

```bash
git fetch upstream
git checkout feature/horizontal-fork-level
git rebase upstream/master
```

If there are conflicts they will almost certainly be in the four files above.
Resolve, then:

```bash
git push --force-with-lease origin feature/horizontal-fork-level
```

## Rebuilding and deploying to Kroki

```bash
# 1. Build the JAR locally
./gradlew build -x test

# 2. Copy to the Kroki build context
cp build/libs/plantuml-*.jar  ../plantuml-custom/kroki-plantuml/plantuml.jar

# 3. Upload to remote
scp ../plantuml-custom/kroki-plantuml/plantuml.jar \
    manager@192.168.0.45:/opt/stacks/utilities/kroki-plantuml/

# 4. Rebuild and restart on the server
ssh manager@192.168.0.45 "\
  cd /opt/stacks/utilities/kroki-plantuml && \
  docker build --no-cache -t kroki-custom:latest . && \
  cd /opt/stacks/utilities && \
  docker compose down && docker compose up -d"
```

The Kroki Dockerfile at `kroki-plantuml/Dockerfile` extends `yuzutech/kroki:latest`
with OpenJDK 21 headless and a shell wrapper at `/usr/bin/plantuml` that runs
`java -jar /opt/plantuml/plantuml.jar`. No native-image needed.

## Re-generating the patch file (if needed)

```bash
git diff upstream/master..feature/horizontal-fork-level \
    -- src/main/java/net/sourceforge/plantuml/ \
    > ../plantuml-horizontal-fork-level.patch
```

# RandomItemSpeedrun

마인크래프트 Paper 1.21.@ 용 랜덤 아이템 스피드런 플러그인

대부분의 코드를 GPT로 썼습니다.
## 빌드 방법



```powershell
cd RandomItemSpeedrun
.\gradlew.bat build
```

빌드가 끝나면 플러그인 JAR가 다음 위치에 생성됩니다.

```text
build/libs/RandomItemSpeedrun-0.1.0.jar
```

macOS 또는 Linux에서는 다음 명령을 사용합니다.

```bash
./gradlew build
```

다른 Paper 버전으로 컴파일 하려면 `gradle.properties`의 `paperApiVersion` 값을 바꾼 뒤 다시 빌드

## 사용 방법

1. 빌드된 JAR 파일을 Paper 서버의 `plugins` 폴더에 넣습니다.
2. 서버를 시작합니다.
3. 콘솔이나 인게임에서 `/randomitem` 명령어를 확인합니다.

```text
/randomitem start
/randomitem stop
/randomitem reroll
/randomitem status
```

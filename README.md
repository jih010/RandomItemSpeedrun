# RandomItemSpeedrun

Paper 1.21.x용 Java Gradle 플러그인 프로젝트 뼈대입니다.

## 요구 사항

- Java 21 이상
- Gradle 8.x 이상
- Paper 1.21.x 서버

## 빌드 방법

프로젝트 디렉터리로 이동한 뒤 빌드합니다.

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

다른 Paper 1.21.x 패치 버전으로 컴파일해야 하면 `gradle.properties`의 `paperApiVersion` 값을 바꾼 뒤 다시 빌드합니다.

## 서버 적용 방법

1. 서버를 중지합니다.
2. 빌드된 JAR 파일을 Paper 서버의 `plugins` 폴더에 넣습니다.
3. 서버를 다시 시작합니다.
4. 콘솔이나 인게임에서 `/randomitem` 명령어를 확인합니다.

현재 구현된 명령어는 다음과 같습니다.

```text
/randomitem start
/randomitem stop
/randomitem reroll
/randomitem status
```

아직 게임 로직은 들어 있지 않고, 각 서브커맨드는 정상 등록 여부를 확인할 수 있는 응답만 반환합니다.

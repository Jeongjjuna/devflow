# devflow

Git + Jira workflow 자동화 CLI

## 요구사항

- Java 21
- Gradle 9.x

## 빌드

```bash
./gradlew shadowJar
```

결과물: `build/libs/devflow-all.jar`

## 설치

```bash
./scripts/install.sh
```

## 사용법

```bash
devflow jira-sync feature/PAY-123
devflow pr-description
devflow release-note
devflow commit-summary
```

## 개발 중 실행

```bash
./gradlew run --args="jira-sync feature/PAY-123"
```

## Java 버전 설정 (권장)

`~/.zshrc`에 추가:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

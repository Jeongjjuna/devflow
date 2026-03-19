# devflow

Git + Jira workflow 자동화 CLI

---

## 요구사항

- Java 21

---

## 설치

### 1. jar 파일 받기

팀원에게 `devflow-all.jar`를 받습니다.

### 2. 설치 실행

```bash
sudo java -jar devflow-all.jar install
```

이 명령어가 하는 일:
- `devflow-all.jar` → `/usr/local/lib/devflow/devflow.jar` 복사
- `/usr/local/bin/devflow` 실행 스크립트 생성

### 3. 확인

```bash
devflow --help
```

---

## 환경변수 설정

`jira-sync` 커맨드 사용 전 아래 환경변수를 설정해야 합니다.
`~/.zshrc` 또는 `~/.bashrc`에 추가하는 것을 권장합니다.

```bash
export JIRA_BASE_URL="https://yourcompany.atlassian.net"
export JIRA_EMAIL="your@email.com"
export JIRA_API_TOKEN="your-api-token"
```

> **API 토큰 발급**: Jira → 계정 설정 → 보안 → API 토큰 관리

설정 후 반영:

```bash
source ~/.zshrc
```

---

## 사용법

### jira-sync

현재 브랜치 이름에서 Jira 이슈 키를 자동으로 감지하고, Jira 이슈의 Description을 업데이트합니다.

```bash
# 1. 작업 중인 Git 프로젝트로 이동
cd /path/to/your-git-project

# 2. Jira 이슈 키가 포함된 브랜치로 체크아웃
git checkout feature/PAY-123-payment-refactor

# 3. 실행
devflow jira-sync "PR 리뷰 완료, 결제 모듈 리팩토링"
```

**출력 예시:**

```
Branch  : feature/PAY-123-payment-refactor
Issue   : PAY-123
Summary : PR 리뷰 완료, 결제 모듈 리팩토링
Updating Jira description...
Done: description updated for PAY-123
```

**브랜치 이름 규칙**: 브랜치 이름 어딘가에 `프로젝트키-숫자` 형식이 포함되면 됩니다.

| 브랜치 이름 | 감지되는 이슈 키 |
|---|---|
| `feature/PAY-123-description` | `PAY-123` |
| `bugfix/PROJ-456` | `PROJ-456` |
| `hotfix/ABC-7-fix-login` | `ABC-7` |
| `main`, `develop` | 오류 (이슈 키 없음) |

### branch-diff

현재 브랜치와 base 브랜치 사이의 변경사항을 출력합니다.

```bash
# main 기준 (기본값)
devflow branch-diff

# 다른 브랜치 기준
devflow branch-diff --base develop
```

**출력 예시:**

```
=== Branch ===
feature/PAY-123-payment-refactor

=== Commits ===
a1b2c3d feat: 결제 모듈 리팩토링
d4e5f6g fix: 예외 처리 추가

=== Changed Files ===
M  src/main/kotlin/payment/PaymentService.kt
A  src/main/kotlin/payment/PaymentException.kt

=== Diff ===
diff --git a/src/main/kotlin/payment/PaymentService.kt b/...
...
```

---

## 에러 처리

| 상황 | 출력 |
|---|---|
| 환경변수 미설정 | `Error: JIRA_BASE_URL not set` |
| 브랜치에 이슈 키 없음 | `Error: No Jira issue key found in branch name: 'main'` |
| 이슈가 Jira에 없음 | `Error: Issue not found (404): PAY-123 does not exist in ...` |
| 인증 실패 | `Error: Authentication failed (401): check JIRA_EMAIL and JIRA_API_TOKEN` |

---

## 빌드 (개발자용)

```bash
./gradlew shadowJar
# 결과물: build/libs/devflow-all.jar
```

### 개발 중 설치 없이 실행

```bash
java -jar build/libs/devflow-all.jar jira-sync "작업 내용"
```

---

## Java 버전 설정

`~/.zshrc`에 추가:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

# 🇯🇵 ➡️ 🇰🇷 Kana2Hangul

일본어 문장을 한국어 발음으로 변환해주는 Java 애플리케이션입니다.

![Java](https://img.shields.io/badge/Java-21-orange)
![License](https://img.shields.io/badge/License-MIT-blue.svg)
![Gradle](https://img.shields.io/badge/Gradle-9.0.0-blue)
![Kuromoji](https://img.shields.io/badge/Kuromoji-0.9.0-green)

## ✨ 주요 기능

- 🔍 **일본어 형태소 분석**: Kuromoji를 활용한 정확한 일본어 텍스트 분석
- 🔄 **카나 변환**: 히라가나/카타카나를 한글 발음으로 변환
- 🎯 **품사 인식**: 조사, 동사, 명사 등 품사에 따른 적절한 공백 처리
- 📚 **사용자 정의 사전**: `customizeDict.txt`를 통한 커스텀 변환 규칙
- 🌏 **한자 변형 처리**: 간체/번체 한자 변형을 고려한 변환
- 🔤 **영어 텍스트 처리**: 일본어 문장 내 영어 단어 적절한 처리

## 🛠️ 기술 스택

- **Java 25**: 최신 Java 버전 사용
- **Gradle 9.0.0**: 빌드 도구
- **Kuromoji**: 일본어 형태소 분석 라이브러리
  - `kuromoji-core`: 핵심 형태소 분석 기능
  - `kuromoji-unidic`: UniDic 사전 지원
- **Apache Commons IO**: 파일 처리 유틸리티

## 🚀 설치 및 실행

### 필수 요구사항

- Java 21 이상
- Gradle (또는 프로젝트에 포함된 Gradle Wrapper 사용)

### 1. 프로젝트 클론

```bash
git clone https://github.com/Kamilake/Kana2Hangul.git
cd Kana2Hangul
```

### 2. 빌드

```bash
./gradlew build
```

### 3. 실행

```bash
./gradlew run
```

또는 JAR 파일을 직접 실행:

```bash
java -jar app/build/libs/app.jar
```

## 📖 사용 예시

### 입력
```
この番組はご覧のスポンサーの提供でお送りします。
```

### 출력
```
입력: この番組はご覧のスポンサーの提供でお送りします。
결과: 코노 반구미와 고란노 스폰사아노 테에쿄오데 오오쿠리 시마스
```

## 🏗️ 프로젝트 구조

```
app/src/main/java/com/kana2hangul/
├── Main.java                          # 메인 애플리케이션
├── extensions/
│   └── StringExtension.java           # 문자열 처리 유틸리티
├── helpers/
│   ├── HangulHelper.java             # 한글 변환 핵심 로직
│   ├── KanaHelper.java               # 카나-한글 변환
│   ├── SpacingHelper.java            # 공백 처리
│   └── VariantHelper.java            # 한자 변형 처리
└── models/
    ├── ConvertedLine.java            # 변환된 라인 데이터
    ├── ConvertedUnit.java            # 변환된 단위 데이터
    └── ReplaceString.java            # 교체 문자열 정보

app/src/main/resources/
├── customizeDict.txt                 # 사용자 정의 변환 사전
└── variants/
    ├── kSimplifiedVariant.txt        # 간체 한자 변형
    └── kTraditionalVariant.txt       # 번체 한자 변형
```

## 🔧 설정 및 커스터마이징

### 사용자 정의 사전

`app/src/main/resources/customizeDict.txt` 파일을 편집하여 특정 단어의 발음을 커스터마이징할 수 있습니다:

```
원문 발음
例文 れいぶん
```

### 한자 변형 설정

- `kSimplifiedVariant.txt`: 간체 한자 변형 규칙
- `kTraditionalVariant.txt`: 번체 한자 변형 규칙

## 🧪 테스트

```bash
./gradlew test
```

## 📄 라이센스

이 프로젝트는 [MIT 라이센스](LICENSE) 하에 배포됩니다.

## 🤝 기여하기

1. Fork 프로젝트
2. Feature 브랜치 생성 (`git checkout -b feature/AmazingFeature`)
3. 변경사항 커밋 (`git commit -m 'Add some AmazingFeature'`)
4. 브랜치에 Push (`git push origin feature/AmazingFeature`)
5. Pull Request 생성

## 📊 변환 과정

1. **텍스트 분할**: 입력 텍스트를 문장 단위로 분할
2. **형태소 분석**: Kuromoji를 사용하여 각 단어를 형태소 단위로 분석
3. **품사 판정**: 각 형태소의 품사 정보 추출
4. **발음 추출**: 각 단어의 가나 읽기 추출
5. **한글 변환**: 가나를 한글 발음으로 변환
6. **공백 처리**: 품사 정보를 바탕으로 적절한 공백 삽입

## 🔍 지원하는 언어 요소

- ✅ 히라가나 (あいうえお...)
- ✅ 카타카나 (アイウエオ...)
- ✅ 한자 (漢字)
- ✅ 영어 알파벳
- ✅ 숫자
- ✅ 문장부호
- ✅ 장음 기호 (ー)
- ✅ 촉음 (っ/ッ)
- ✅ 요음 (きゃ/キャ...)

## 🌟 특별한 처리

- **조사 처리**: 일본어 조사는 공백 없이 붙여서 표기
- **장음 처리**: 장음 기호(ー)를 적절한 모음으로 변환
- **촉음 처리**: 작은 つ를 받침 'ㅅ'으로 변환
- **요음 처리**: きゃ, しゅ 등의 복합 가나를 정확히 변환

## 🙏 감사 인사

이 프로젝트는 다음 멋진 프로젝트들로부터 아이디어와 영감을 받아 개발되었습니다:

- **[RomajiConverter.WinUI by monoletP](https://github.com/monoletP/RomajiConverter.WinUI)** - WinUI3를 사용한 일본어 한글 발음 변환기 GUI
- **[RomajiConverter.WinUI by xyh20180101](https://github.com/xyh20180101/RomajiConverter.WinUI)** - 해당 프로젝트의 원본 프로젝트 (使用WinUI 3框架开发的Win11风格罗马音转换器)

두 프로젝트 모두 일본어 변환 기술에 대한 훌륭한 아이디어와 구현 방법을 제공해주었으며, 이 Java 버전을 개발하는 데 큰 도움이 되었습니다. 감사합니다! 🙇‍♂️

---

**Made with ❤️ by [Kamilake](https://github.com/Kamilake)**
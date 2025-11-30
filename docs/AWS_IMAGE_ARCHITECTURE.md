# AWS 이미지 관리 아키텍처 설계 문서

## 📋 목차
1. [개요](#개요)
2. [AWS 서비스 선택](#aws-서비스-선택)
3. [아키텍처 설계](#아키텍처-설계)
4. [구현 방안](#구현-방안)
5. [비용 분석](#비용-분석)
6. [보안 고려사항](#보안-고려사항)
7. [구현 단계별 가이드](#구현-단계별-가이드)

---

## 개요

MSA 프로젝트에서 이미지 관리를 위한 AWS 서비스 조합 및 아키텍처를 제안합니다.

### 주요 요구사항
- 메뉴 이미지 관리 (Product Service)
- 게시판 이미지 첨부 (Board Service)
- 사용자 프로필 이미지 (향후 확장)
- 이미지 업로드/다운로드 API
- 이미지 최적화 및 리사이징
- CDN을 통한 빠른 이미지 전송

---

## AWS 서비스 선택

### 1. **Amazon S3 (Simple Storage Service)** ⭐ 필수

**역할**: 이미지 파일 저장소

**장점**:
- 무제한 스토리지 용량
- 높은 내구성 (99.999999999% - 11개 9)
- 저렴한 비용 (GB당 $0.023/월)
- RESTful API로 쉬운 통합
- 버전 관리 및 라이프사이클 정책 지원

**사용 시나리오**:
- 원본 이미지 저장
- 이미지 메타데이터 저장 (DB에는 S3 URL만 저장)

**비용 예시**:
- 10GB 저장: 약 $0.23/월
- 1,000건 PUT 요청: 약 $0.005
- 10,000건 GET 요청: 약 $0.0004

---

### 2. **Amazon CloudFront** ⭐ 강력 권장

**역할**: CDN (Content Delivery Network) - 이미지 전송 가속화

**장점**:
- 전 세계 엣지 로케이션을 통한 빠른 이미지 전송
- S3 직접 접근 부하 감소
- HTTPS 지원
- 캐싱으로 비용 절감
- DDoS 보호

**사용 시나리오**:
- S3 버킷을 오리진으로 설정
- 이미지 URL은 CloudFront URL 사용

**비용 예시**:
- 첫 10TB 전송: $0.085/GB
- 100GB 전송/월: 약 $8.5/월

---

### 3. **AWS Lambda** (선택사항)

**역할**: 이미지 리사이징 및 최적화

**장점**:
- 서버리스로 관리 부담 없음
- S3 이벤트 트리거로 자동 처리
- 필요할 때만 비용 발생

**사용 시나리오**:
- 원본 이미지 업로드 시 자동으로 썸네일 생성
- 이미지 포맷 변환 (WebP 등)

**비용 예시**:
- 1,000건 처리/월: 약 $0.20

---

### 4. **Amazon Rekognition** (선택사항 - 향후)

**역할**: 이미지 분석 및 태깅

**사용 시나리오**:
- 자동 이미지 태깅
- 부적절한 이미지 필터링

---

## 아키텍처 설계

### 전체 아키텍처 다이어그램

```
┌─────────────────────────────────────────────────────────────┐
│                        Client Layer                          │
│                    (웹 브라우저, 모바일 앱)                    │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    Gateway Service (8000)                   │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Spring Cloud Gateway                                  │  │
│  │  - /api/images/** → Image Service 라우팅              │  │
│  └──────────────────────────────────────────────────────┘  │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│              Image Service (8006) - 신규 서비스              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  - POST /api/images/upload                            │  │
│  │  - GET  /api/images/{id}                              │  │
│  │  - DELETE /api/images/{id}                            │  │
│  │  - AWS S3 SDK 통합                                     │  │
│  │  - 이미지 메타데이터 관리 (H2 DB)                       │  │
│  └──────────────────────────────────────────────────────┘  │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    Amazon S3                                │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  버킷: cafe-images-prod                                │  │
│  │  - /menus/        (메뉴 이미지)                        │  │
│  │  - /posts/        (게시판 이미지)                       │  │
│  │  - /thumbnails/   (썸네일 - Lambda 생성)              │  │
│  └──────────────────────────────────────────────────────┘  │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│              Amazon CloudFront (CDN)                        │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Distribution: d1234567890.cloudfront.net             │  │
│  │  - S3를 오리진으로 설정                                │  │
│  │  - HTTPS 강제                                         │  │
│  │  - 캐싱 정책 설정                                      │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

### 서비스 간 통신 흐름

#### 이미지 업로드 흐름
```
1. Client → Gateway → Image Service
2. Image Service → S3 (이미지 업로드)
3. Image Service → H2 DB (메타데이터 저장)
4. Image Service → Client (CloudFront URL 반환)
5. (선택) S3 이벤트 → Lambda (썸네일 생성)
```

#### 이미지 다운로드 흐름
```
1. Client → CloudFront URL (직접 접근)
2. CloudFront → S3 (캐시 미스 시)
3. CloudFront → Client (캐시된 이미지 전송)
```

---

## 구현 방안

### 옵션 1: 신규 Image-Service 생성 (권장) ⭐

**장점**:
- MSA 원칙 준수 (단일 책임 원칙)
- 독립적인 확장 가능
- 다른 서비스와 낮은 결합도
- 이미지 관련 로직 집중화

**구조**:
```
image-service/
├── src/main/java/com/example/image/
│   ├── ImageApplication.java
│   ├── controller/
│   │   └── ImageController.java
│   ├── service/
│   │   ├── S3Service.java
│   │   └── ImageService.java
│   ├── entity/
│   │   └── ImageMetadata.java
│   ├── repository/
│   │   └── ImageMetadataRepository.java
│   └── config/
│       └── S3Config.java
└── src/main/resources/
    └── application.properties
```

---

### 옵션 2: 기존 서비스에 통합

**Product-Service에 통합**:
- 메뉴 이미지만 관리
- 간단한 구현
- 하지만 게시판 이미지는 별도 처리 필요

**Gateway-Service에 통합**:
- 모든 이미지 처리 중앙화
- 하지만 Gateway는 라우팅에 집중해야 함

---

## 비용 분석

### 월 예상 비용 (이미지 1,000개, 총 10GB 기준)

| 서비스 | 사용량 | 비용 |
|--------|--------|------|
| **S3 Storage** | 10GB | $0.23 |
| **S3 PUT 요청** | 1,000건 | $0.005 |
| **S3 GET 요청** | 10,000건 | $0.0004 |
| **CloudFront 전송** | 100GB | $8.50 |
| **Lambda (선택)** | 1,000건 | $0.20 |
| **총계** | | **약 $8.94/월** |

### 비용 최적화 팁

1. **S3 라이프사이클 정책**
   - 90일 후 Glacier로 이동 (저장 비용 90% 절감)
   - 365일 후 삭제

2. **CloudFront 캐싱**
   - 캐시 TTL 설정 (1년)
   - S3 직접 접근 최소화

3. **이미지 최적화**
   - WebP 포맷 사용 (용량 30% 감소)
   - 적절한 해상도로 리사이징

---

## 보안 고려사항

### 1. S3 버킷 정책

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Deny",
      "Principal": "*",
      "Action": "s3:*",
      "Resource": "arn:aws:s3:::cafe-images-prod/*",
      "Condition": {
        "StringNotEquals": {
          "aws:Referer": "https://yourdomain.com"
        }
      }
    }
  ]
}
```

### 2. IAM 역할 및 정책

**Image-Service용 IAM 역할**:
```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "s3:PutObject",
        "s3:GetObject",
        "s3:DeleteObject"
      ],
      "Resource": "arn:aws:s3:::cafe-images-prod/*"
    }
  ]
}
```

### 3. 이미지 업로드 검증

- 파일 타입 검증 (JPEG, PNG, WebP만 허용)
- 파일 크기 제한 (최대 10MB)
- 이미지 스캔 (바이러스, 부적절한 콘텐츠)

### 4. CloudFront 보안

- HTTPS 강제
- Signed URL (선택사항 - 프리미엄 콘텐츠용)
- Origin Access Control (OAC)

---

## 구현 단계별 가이드

### Phase 1: 기본 S3 통합 (최소 구현)

**목표**: 이미지 업로드/다운로드 기본 기능

1. **AWS S3 버킷 생성**
   ```bash
   aws s3 mb s3://cafe-images-prod --region ap-northeast-2
   ```

2. **Image-Service 생성**
   - Spring Boot 프로젝트 생성
   - AWS SDK for Java v2 의존성 추가
   - S3 업로드/다운로드 API 구현

3. **Gateway 라우팅 추가**
   ```properties
   spring.cloud.gateway.routes[5].id=image-service
   spring.cloud.gateway.routes[5].uri=lb://IMAGE-SERVICE
   spring.cloud.gateway.routes[5].predicates[0]=Path=/api/images/**
   ```

---

### Phase 2: CloudFront 통합 (성능 최적화)

**목표**: CDN을 통한 빠른 이미지 전송

1. **CloudFront Distribution 생성**
   - S3 버킷을 오리진으로 설정
   - HTTPS 강제
   - 캐싱 정책 설정

2. **Image-Service 수정**
   - 업로드 후 CloudFront URL 반환
   - 환경 변수로 CloudFront 도메인 관리

---

### Phase 3: 이미지 최적화 (고급 기능)

**목표**: 자동 리사이징 및 포맷 변환

1. **Lambda 함수 생성**
   - S3 PUT 이벤트 트리거
   - 이미지 리사이징 (Thumbnail, Medium, Large)
   - WebP 변환

2. **Image-Service 확장**
   - 다양한 크기 이미지 URL 제공
   - 메타데이터에 이미지 크기 정보 저장

---

### Phase 4: 기존 서비스 통합

**목표**: Product-Service, Board-Service와 연동

1. **Product-Service 수정**
   - Menu 엔티티에 `imageUrl` 필드 추가
   - 이미지 업로드 시 Image-Service 호출

2. **Board-Service 수정**
   - Post 엔티티에 이미지 첨부 기능 추가
   - 다중 이미지 업로드 지원

---

## 추천 구현 순서

### 🎯 최소 구현 (1주일)
1. ✅ AWS S3 버킷 생성
2. ✅ Image-Service 기본 구조 생성
3. ✅ S3 업로드/다운로드 API 구현
4. ✅ Gateway 라우팅 추가

### 🚀 성능 최적화 (추가 1주일)
5. ✅ CloudFront Distribution 생성
6. ✅ CloudFront URL 반환 로직 추가

### 💎 고급 기능 (추가 2주일)
7. ✅ Lambda 리사이징 함수 구현
8. ✅ 다중 크기 이미지 지원
9. ✅ 기존 서비스 통합

---

## 기술 스택

### Image-Service 의존성

```gradle
dependencies {
    // Spring Boot
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    
    // AWS SDK
    implementation 'software.amazon.awssdk:s3:2.20.0'
    implementation 'software.amazon.awssdk:auth:2.20.0'
    
    // Database
    runtimeOnly 'com.h2database:h2'
    
    // Eureka Client
    implementation 'org.springframework.cloud:spring-cloud-starter-netflix-eureka-client'
    
    // Lombok
    compileOnly 'org.projectlombok:lombok'
}
```

---

## 환경 변수 설정

### Image-Service application.properties

```properties
# AWS S3 설정
aws.s3.bucket-name=cafe-images-prod
aws.s3.region=ap-northeast-2
aws.s3.access-key=${AWS_ACCESS_KEY_ID}
aws.s3.secret-key=${AWS_SECRET_ACCESS_KEY}

# CloudFront 설정
aws.cloudfront.domain=d1234567890.cloudfront.net
aws.cloudfront.enabled=true

# 이미지 설정
image.max-size=10485760  # 10MB
image.allowed-types=jpeg,jpg,png,webp
```

### Kubernetes Secret 생성

```yaml
apiVersion: v1
kind: Secret
metadata:
  name: aws-credentials
type: Opaque
stringData:
  AWS_ACCESS_KEY_ID: your-access-key
  AWS_SECRET_ACCESS_KEY: your-secret-key
```

---

## 다음 단계

1. **AWS 계정 설정**
   - IAM 사용자 생성
   - S3 버킷 생성
   - CloudFront Distribution 생성 (선택)

2. **Image-Service 구현**
   - 프로젝트 구조 생성
   - S3 통합 코드 작성
   - API 엔드포인트 구현

3. **테스트**
   - 로컬 환경에서 S3 연결 테스트
   - 이미지 업로드/다운로드 테스트

4. **배포**
   - Docker 이미지 빌드
   - Kubernetes 배포
   - 환경 변수 설정

---

## 참고 자료

- [AWS S3 공식 문서](https://docs.aws.amazon.com/s3/)
- [AWS CloudFront 공식 문서](https://docs.aws.amazon.com/cloudfront/)
- [AWS SDK for Java v2](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/home.html)
- [Spring Cloud Gateway](https://spring.io/projects/spring-cloud-gateway)

---

**작성일**: 2024년
**버전**: 1.0
**작성자**: AI Assistant


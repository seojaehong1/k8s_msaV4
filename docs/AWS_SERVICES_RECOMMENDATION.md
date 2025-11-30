# AWS 서비스 추천 가이드 - MSA 카페 주문 관리 시스템

## 📋 목차
1. [현재 프로젝트 상황 분석](#현재-프로젝트-상황-분석)
2. [AWS 서비스 추천 매트릭스](#aws-서비스-추천-매트릭스)
3. [서비스별 상세 추천](#서비스별-상세-추천)
4. [전체 아키텍처](#전체-아키텍처)
5. [비용 분석](#비용-분석)
6. [마이그레이션 로드맵](#마이그레이션-로드맵)

---

## 현재 프로젝트 상황 분석

### 현재 기술 스택
- **아키텍처**: MSA (7개 마이크로서비스)
- **프레임워크**: Spring Boot 3.1.5, Spring Cloud
- **데이터베이스**: H2 (인메모리) ⚠️ **프로덕션 교체 필요**
- **서비스 디스커버리**: Eureka
- **메시징**: RabbitMQ
- **컨테이너**: Docker, Kubernetes
- **API Gateway**: Spring Cloud Gateway

### 현재 서비스 목록
1. **gateway-service** (8000) - API Gateway
2. **eureka-server** (8761) - 서비스 디스커버리
3. **product-service** (8001) - 상품 관리
4. **order-service** (8002) - 주문 관리
5. **board-service** (8003) - 게시판
6. **inventory-service** (8004) - 재고 관리
7. **notification-service** (8005) - 알림

### 프로덕션 배포 시 필요 사항
- ✅ 데이터베이스 교체 (H2 → 프로덕션 DB)
- ✅ 이미지 저장소
- ✅ 모니터링 및 로깅
- ✅ CI/CD 파이프라인
- ✅ 보안 강화
- ✅ 확장성 고려

---

## AWS 서비스 추천 매트릭스

### 필수 서비스 (Must Have) ⭐⭐⭐

| 현재 구성 | AWS 추천 서비스 | 이유 | 우선순위 |
|----------|----------------|------|---------|
| **H2 Database** | **Amazon RDS (MySQL/PostgreSQL)** | 프로덕션 DB, 자동 백업, 고가용성 | 🔥 최우선 |
| **Kubernetes** | **Amazon EKS** | 관리형 K8s, 자동 스케일링 | 🔥 최우선 |
| **이미지 저장** | **Amazon S3** | 무제한 스토리지, 저렴한 비용 | 🔥 최우선 |
| **이미지 CDN** | **Amazon CloudFront** | 빠른 이미지 전송 | ⭐ 높음 |

### 권장 서비스 (Should Have) ⭐⭐

| 현재 구성 | AWS 추천 서비스 | 이유 | 우선순위 |
|----------|----------------|------|---------|
| **RabbitMQ** | **Amazon MQ** 또는 **기존 RabbitMQ 유지** | 관리형 메시징, 자동 패치 | ⭐ 중간 |
| **로드 밸런싱** | **Application Load Balancer (ALB)** | EKS 트래픽 분산 | ⭐ 높음 |
| **모니터링** | **Amazon CloudWatch** | 로그, 메트릭, 알람 | ⭐ 높음 |
| **시크릿 관리** | **AWS Secrets Manager** | DB 비밀번호, API 키 관리 | ⭐ 중간 |

### 선택 서비스 (Nice to Have) ⭐

| 기능 | AWS 추천 서비스 | 이유 | 우선순위 |
|------|----------------|------|---------|
| **CI/CD** | **AWS CodePipeline + CodeBuild** | 자동 배포 파이프라인 | ⭐ 낮음 |
| **이미지 최적화** | **AWS Lambda** | 자동 리사이징 | ⭐ 낮음 |
| **분산 추적** | **AWS X-Ray** | 마이크로서비스 추적 | ⭐ 낮음 |
| **캐싱** | **Amazon ElastiCache (Redis)** | 세션, 캐시 관리 | ⭐ 낮음 |

---

## 서비스별 상세 추천

### 1. 데이터베이스: Amazon RDS ⭐⭐⭐

#### 문제점
- **H2는 인메모리 DB**: 서버 재시작 시 데이터 손실
- **프로덕션 부적합**: 동시성, 성능 제한
- **백업/복구 없음**: 데이터 보호 불가

#### 해결책: Amazon RDS

**추천 옵션 1: Amazon RDS for MySQL** (가장 추천)
- ✅ Spring Boot와 완벽 호환
- ✅ 비용 효율적 (t3.micro: 약 $15/월)
- ✅ 자동 백업, 스냅샷
- ✅ Multi-AZ 고가용성 지원
- ✅ 읽기 전용 복제본 지원

**추천 옵션 2: Amazon Aurora MySQL** (고성능 필요 시)
- ✅ RDS보다 5배 빠른 성능
- ✅ 자동 스케일링
- ✅ 비용: 약 $50/월 (서버리스 옵션 가능)

#### 아키텍처 제안

**옵션 A: 서비스별 독립 DB** (MSA 원칙 준수) ⭐ 추천
```
product-service    → RDS MySQL (product-db)
order-service      → RDS MySQL (order-db)
board-service      → RDS MySQL (board-db)
inventory-service  → RDS MySQL (inventory-db)
```

**옵션 B: 단일 DB, 스키마 분리** (비용 절감)
```
모든 서비스 → RDS MySQL (cafe-msa-db)
  ├── product_schema
  ├── order_schema
  ├── board_schema
  └── inventory_schema
```

#### 비용 비교

| 구성 | 월 비용 | 장점 | 단점 |
|------|--------|------|------|
| **옵션 A (4개 DB)** | 약 $60 | 완전한 독립성, 확장 용이 | 비용 높음 |
| **옵션 B (1개 DB)** | 약 $15 | 비용 절감 | 서비스 간 영향 가능 |

**추천**: 초기에는 **옵션 B (1개 DB, 스키마 분리)**, 트래픽 증가 시 **옵션 A로 마이그레이션**

---

### 2. 컨테이너 오케스트레이션: Amazon EKS ⭐⭐⭐

#### 현재 상황
- Kubernetes 배포 파일 준비됨 (`k8s/` 폴더)
- 로컬/개발 환경용

#### 해결책: Amazon EKS

**장점**:
- ✅ 관리형 Kubernetes (마스터 노드 관리 불필요)
- ✅ 자동 스케일링 (HPA 지원)
- ✅ AWS 서비스와 통합 용이
- ✅ 고가용성 (Multi-AZ)

**구성 예시**:
```
EKS Cluster (cafe-msa-cluster)
├── Node Group (t3.medium x 2)
│   ├── gateway-service (2 replicas)
│   ├── product-service (2 replicas)
│   ├── order-service (2 replicas)
│   └── ...
└── Auto Scaling: 2-10 nodes
```

**비용**:
- EKS 클러스터: $0.10/시간 (약 $73/월)
- Worker Nodes: t3.medium x 2 = 약 $60/월
- **총계: 약 $133/월**

---

### 3. 이미지 저장소: Amazon S3 + CloudFront ⭐⭐⭐

#### 필요성
- 메뉴 이미지
- 게시판 첨부 이미지
- 사용자 프로필 이미지 (향후)

#### 해결책

**Amazon S3**: 이미지 저장
- 버킷: `cafe-images-prod`
- 폴더 구조:
  ```
  /menus/        (메뉴 이미지)
  /posts/        (게시판 이미지)
  /thumbnails/   (썸네일)
  ```

**Amazon CloudFront**: CDN
- S3를 오리진으로 설정
- 전 세계 빠른 이미지 전송
- HTTPS 강제

**비용**: 약 $8-10/월 (10GB 저장, 100GB 전송 기준)

---

### 4. 메시징: Amazon MQ vs 기존 RabbitMQ ⭐⭐

#### 옵션 비교

**옵션 1: Amazon MQ (RabbitMQ 관리형)** ⭐ 추천
- ✅ 자동 패치 및 업데이트
- ✅ 고가용성 (Multi-AZ)
- ✅ 모니터링 통합
- ❌ 비용: 약 $20-30/월

**옵션 2: EKS에서 RabbitMQ StatefulSet 유지** (현재 구성)
- ✅ 비용 절감 (EKS 노드 비용만)
- ✅ 완전한 제어
- ❌ 직접 관리 필요

**추천**: 초기에는 **옵션 2 (EKS에서 유지)**, 트래픽 증가 시 **옵션 1로 마이그레이션**

---

### 5. 로드 밸런싱: Application Load Balancer (ALB) ⭐⭐

#### 필요성
- EKS 클러스터 외부 접근
- HTTPS 종료
- 헬스 체크

#### 구성
```
Internet → ALB → EKS Ingress Controller → Services
```

**비용**: 약 $16/월 + 데이터 전송 비용

---

### 6. 모니터링: Amazon CloudWatch ⭐⭐

#### 기능
- **로그 수집**: 각 서비스 로그 중앙화
- **메트릭**: CPU, 메모리, 요청 수
- **알람**: 이상 상황 알림
- **대시보드**: 시각화

#### 비용
- 로그 수집: 첫 5GB 무료, 이후 $0.50/GB
- 메트릭: 첫 10개 무료
- **예상: 약 $5-10/월**

---

### 7. 시크릿 관리: AWS Secrets Manager ⭐⭐

#### 필요성
- RDS 비밀번호
- JWT 시크릿 키
- AWS 액세스 키

#### 사용 예시
```java
// Spring Boot에서 Secrets Manager 사용
@Value("${spring.datasource.password}")
private String dbPassword; // Secrets Manager에서 자동 주입
```

**비용**: $0.40/시크릿/월 (약 $2-5/월)

---

### 8. CI/CD: AWS CodePipeline + CodeBuild (선택) ⭐

#### 필요성
- 자동 빌드 및 배포
- 코드 변경 시 자동 업데이트

#### 파이프라인
```
GitHub → CodeBuild → ECR → EKS (자동 배포)
```

**비용**: CodeBuild $0.005/분 (약 $10-20/월)

---

## 전체 아키텍처

### AWS 배포 아키텍처 다이어그램

```
┌─────────────────────────────────────────────────────────────┐
│                        Internet                             │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│              Application Load Balancer (ALB)                 │
│              - HTTPS 종료                                    │
│              - 라우팅                                        │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    Amazon EKS Cluster                      │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Node Group (t3.medium x 2-10)                       │  │
│  │  ┌──────────────┐  ┌──────────────┐                │  │
│  │  │ Gateway       │  │ Product       │                │  │
│  │  │ Service       │  │ Service       │                │  │
│  │  └──────────────┘  └──────────────┘                │  │
│  │  ┌──────────────┐  ┌──────────────┐                │  │
│  │  │ Order        │  │ Inventory     │                │  │
│  │  │ Service      │  │ Service       │                │  │
│  │  └──────────────┘  └──────────────┘                │  │
│  │  ┌──────────────┐  ┌──────────────┐                │  │
│  │  │ Board        │  │ Notification  │                │  │
│  │  │ Service      │  │ Service       │                │  │
│  │  └──────────────┘  └──────────────┘                │  │
│  │  ┌──────────────┐  ┌──────────────┐                │  │
│  │  │ Eureka       │  │ RabbitMQ     │                │  │
│  │  │ Server       │  │ (StatefulSet)│                │  │
│  │  └──────────────┘  └──────────────┘                │  │
│  └──────────────────────────────────────────────────────┘  │
└────────────────────────┬────────────────────────────────────┘
                         │
         ┌───────────────┼───────────────┐
         │               │               │
         ▼               ▼               ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ Amazon RDS   │ │ Amazon S3   │ │ CloudWatch   │
│ (MySQL)      │ │ (Images)     │ │ (Monitoring) │
│              │ │              │ │              │
│ cafe-msa-db  │ │ cafe-images │ │ Logs/Metrics │
│ - product    │ │ - menus/    │ │ - Alarms     │
│ - order      │ │ - posts/    │ │              │
│ - board      │ │              │ │              │
│ - inventory  │ │              │ │              │
└──────────────┘ └──────────────┘ └──────────────┘
                         │
                         ▼
              ┌──────────────────────┐
              │  Amazon CloudFront   │
              │  (CDN)               │
              │  - S3 오리진          │
              └──────────────────────┘
```

---

## 비용 분석

### 월 예상 비용 (중소규모 트래픽 기준)

| 서비스 | 구성 | 월 비용 |
|--------|------|---------|
| **Amazon EKS** | 클러스터 + 2 nodes (t3.medium) | $133 |
| **Amazon RDS** | MySQL db.t3.micro (1개, 스키마 분리) | $15 |
| **Amazon S3** | 10GB 저장 | $0.23 |
| **CloudFront** | 100GB 전송 | $8.50 |
| **ALB** | Application Load Balancer | $16 |
| **CloudWatch** | 로그 + 메트릭 | $5 |
| **Secrets Manager** | 5개 시크릿 | $2 |
| **총계** | | **약 $180/월** |

### 비용 최적화 팁

1. **RDS**: 단일 DB + 스키마 분리 (초기)
2. **EKS**: Spot Instances 사용 (약 70% 절감)
3. **S3**: 라이프사이클 정책 (오래된 이미지 Glacier 이동)
4. **CloudFront**: 캐싱 최적화

### 예상 비용 범위

- **최소 구성** (개발/테스트): 약 $100/월
- **표준 구성** (프로덕션): 약 $180-250/월
- **고가용성 구성** (Multi-AZ): 약 $350-500/월

---

## 마이그레이션 로드맵

### Phase 1: 기본 인프라 구축 (1-2주) 🔥 최우선

**목표**: 프로덕션 배포 가능한 기본 환경

1. ✅ **Amazon RDS 생성**
   - MySQL 인스턴스 생성
   - 데이터베이스 및 스키마 생성
   - 연결 정보 설정

2. ✅ **Amazon EKS 클러스터 생성**
   - EKS 클러스터 생성
   - Node Group 설정
   - kubectl 설정

3. ✅ **애플리케이션 마이그레이션**
   - H2 → RDS 연결 변경
   - application.properties 수정
   - 데이터 마이그레이션 스크립트

4. ✅ **배포 테스트**
   - EKS에 서비스 배포
   - 연결 테스트

---

### Phase 2: 이미지 및 CDN (1주)

**목표**: 이미지 관리 시스템 구축

1. ✅ **Amazon S3 버킷 생성**
   - 버킷 생성 및 권한 설정
   - Image-Service 구현

2. ✅ **CloudFront Distribution 생성**
   - S3 오리진 설정
   - HTTPS 강제

3. ✅ **기존 서비스 통합**
   - Product-Service에 이미지 URL 필드 추가
   - Board-Service에 이미지 첨부 기능 추가

---

### Phase 3: 모니터링 및 보안 (1주)

**목표**: 운영 안정성 확보

1. ✅ **CloudWatch 설정**
   - 로그 수집 설정
   - 메트릭 대시보드 생성
   - 알람 설정

2. ✅ **ALB 설정**
   - 로드 밸런서 생성
   - HTTPS 인증서 설정
   - EKS와 연결

3. ✅ **Secrets Manager 설정**
   - DB 비밀번호 저장
   - 애플리케이션에서 참조

---

### Phase 4: CI/CD 및 최적화 (2주)

**목표**: 자동화 및 성능 최적화

1. ✅ **CI/CD 파이프라인 구축**
   - CodePipeline 생성
   - 자동 빌드/배포 설정

2. ✅ **성능 최적화**
   - Auto Scaling 설정
   - 캐싱 전략
   - 데이터베이스 최적화

---

## 구현 우선순위 요약

### 🔥 최우선 (즉시 필요)
1. **Amazon RDS** - H2 교체
2. **Amazon EKS** - 컨테이너 오케스트레이션
3. **Amazon S3** - 이미지 저장소

### ⭐ 높은 우선순위 (1개월 내)
4. **CloudFront** - 이미지 CDN
5. **ALB** - 로드 밸런싱
6. **CloudWatch** - 모니터링

### ⭐ 중간 우선순위 (2-3개월 내)
7. **Secrets Manager** - 보안 강화
8. **Amazon MQ** - 메시징 (선택)

### ⭐ 낮은 우선순위 (향후)
9. **CodePipeline** - CI/CD
10. **X-Ray** - 분산 추적
11. **ElastiCache** - 캐싱

---

## 다음 단계

1. **AWS 계정 준비**
   - AWS 계정 생성
   - IAM 사용자 및 권한 설정

2. **Phase 1 시작**
   - RDS 인스턴스 생성
   - 데이터베이스 마이그레이션 스크립트 작성

3. **문서 참고**
   - 각 서비스별 상세 설정 가이드 작성 예정

---

## 참고 자료

- [Amazon RDS 공식 문서](https://docs.aws.amazon.com/rds/)
- [Amazon EKS 공식 문서](https://docs.aws.amazon.com/eks/)
- [Amazon S3 공식 문서](https://docs.aws.amazon.com/s3/)
- [AWS Well-Architected Framework](https://aws.amazon.com/architecture/well-architected/)

---

**작성일**: 2024년
**버전**: 1.0
**작성자**: AI Assistant


# Microservices Architecture Documentation

## System Architecture Overview

```mermaid
graph TB
    subgraph Client["Client Layer"]
        A[Mobile App]
        B[Swagger UI]
    end
    
    subgraph Gateway["API Gateway"]
        G[Spring Cloud Gateway]
    end
    
    subgraph HabitService["Habit Service"]
        HC[HabitController]
        GC[GoalController]
        HS[HabitService]
        GS[GoalService]
        HR[HabitRepository]
        GR[GoalRepository]
        H[(Habit DB)]
    end
    
    subgraph TrackingService["Tracking Service"]
        EC[EventController]
        TS[TrackingService]
        ER[EventRepository]
        T[(Tracking DB)]
    end
    
    subgraph ReviewService["Review Service"]
        RC[ReviewController]
        RS[ReviewService]
        WR[WeeklySummaryRepository]
        R[(Review DB)]
        ESC[ExternalServiceClient]
    end
    
    A -->|HTTP/REST | G
    B -->|HTTP/REST | G
    
    G -->|/api/habits/**| HC
    G -->|/api/habits/123456/goals/**| GC
    G -->|/api/events/**| EC
    G -->|/api/review/**| RC
    
    HC --> HS
    GC --> GS
    HS --> HR
    GS --> GR
    HR --> H
    GR --> H
    
    EC --> TS
    TS --> ER
    ER --> T
    
    RC --> RS
    RS --> WR
    WR --> R
    RS --> ESC
    
    ESC -.->|WebClient| HC
    ESC -.->|WebClient| EC
```

## Database Schema

### Habit Service Database

```mermaid
erDiagram
    HABITS {
        VARCHAR id PK
        VARCHAR user_id FK
        VARCHAR name
        TIMESTAMP created_at
    }
    
    GOALS {
        VARCHAR id PK
        VARCHAR habit_id FK
        VARCHAR period_type
        INTEGER goal_limit
        DATE start_date
        DATE end_date
        VARCHAR status
        VARCHAR reward
        VARCHAR punishment
        TIMESTAMP created_at
    }
    
    HABITS ||--o{ GOALS : "has many"
    
    HABITS {
        String id PK
        String userId
        String name
        LocalDateTime createdAt
    }
    
    GOALS {
        String id PK
        String habitId FK
        PeriodType periodType
        int goalLimit
        LocalDate startDate
        LocalDate endDate
        GoalStatus status
        String reward
        String punishment
        LocalDateTime createdAt
    }
```

### Tracking Service Database

```mermaid
erDiagram
    CONSUMPTION_EVENTS {
        VARCHAR id PK
        VARCHAR habit_id FK
        TIMESTAMP timestamp
        INTEGER amount
    }
    
    CONSUMPTION_EVENTS {
        String id PK
        String habitId FK
        LocalDateTime timestamp
        int amount
    }
```

### Review Service Database

```mermaid
erDiagram
    WEEKLY_SUMMARIES {
        VARCHAR id PK
        VARCHAR habit_id FK
        DATE week_start
        INTEGER total_consumed
        INTEGER weekly_limit
        BOOLEAN success
        DATE created_at
    }
    
    WEEKLY_SUMMARIES {
        String id PK
        String habitId FK
        LocalDate weekStart
        int totalConsumed
        int weeklyLimit
        boolean success
        LocalDate createdAt
    }
```

## Service Communication Flow

### Week Closure Process

```mermaid
sequenceDiagram
    participant C as Client
    participant G as API Gateway
    participant RC as ReviewController
    participant RS as ReviewService
    participant ESC as ExternalServiceClient
    participant TS as TrackingService
    participant HS as HabitService
    participant DB as ReviewDB
    
    C->>G: POST /api/review/{habitId}/close-week
    G->>RC: Forward request
    
    par Get Events & Goal
        RC->>RS: closeWeek(habitId)
        RS->>ESC: getEventsForHabit()
        ESC->>TS: GET /api/events?habitId=&from=&to=
        TS-->>ESC: List<ConsumptionEventDto>
        
        RS->>ESC: getActiveGoal()
        ESC->>HS: GET /api/habits/{habitId}/goals/active
        HS-->>ESC: GoalDto
    end
    
    RS->>RS: Calculate totalConsumed
    RS->>RS: Determine success/failure
    
    RS->>ESC: closeGoal(habitId, today, success)
    ESC->>HS: POST /api/habits/{habitId}/goals/close
    Note over HS: Set status=COMPLETED/FAILED<br/>endDate=today
    HS-->>ESC: Updated GoalDto
    
    RS->>RS: Create WeeklySummary
    RS->>DB: Save weekly summary
    
    RS-->>C: CloseWeekResponse<br/>{total, limit, success,<br/>suggestedLimit}
```

### Goal Creation Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant G as API Gateway
    participant GC as GoalController
    participant GS as GoalService
    participant GR as GoalRepository
    participant DB as HabitDB
    
    C->>G: POST /api/habits/{habitId}/goals
    G->>GC: Forward request
    GC->>GS: createGoal(habitId, limit,<br/>startDate, reward, punishment)
    
    GS->>GS: Check for active goal
    GS->>GR: Find by habitId AND status=ACTIVE
    
    alt Active goal exists
        GR-->>GS: Return active goal
        GS->>GS: Deactivate old goal<br/>(status=COMPLETED)
        GS->>GR: Save updated goal
    end
    
    GS->>GS: Calculate endDate = startDate + 6 days
    GS->>GS: Create new Goal<br/>(status=ACTIVE)
    GS->>GR: Save new goal
    GR-->>GS: Saved goal
    
    GS-->>GC: Return Goal entity
    GC->>GC: Map to GoalDto
    GC-->>C: Return GoalDto (201 Created)
```

## Component Diagrams

### Habit Service Components

```mermaid
classDiagram
    class HabitController {
        -HabitService habitService
        -HabitMapper habitMapper
        +createHabit(request) ResponseEntity
        +getHabits(userId) ResponseEntity
    }
    
    class GoalController {
        -GoalService goalService
        -GoalMapper goalMapper
        +createGoal(habitId, request) ResponseEntity
        +getActiveGoal(habitId) ResponseEntity
        +getGoalsHistory(habitId) ResponseEntity
        +closeGoal(habitId, request) ResponseEntity
    }
    
    class HabitService {
        -HabitRepository habitRepository
        +createHabit(userId, name) Habit
        +getHabitsByUserId(userId) List~Habit~
    }
    
    class GoalService {
        -GoalRepository goalRepository
        +createGoal(habitId, limit, startDate,<br/>reward, punishment) Goal
        +getActiveGoal(habitId) Goal
        +getGoalsHistory(habitId) List~Goal~
        +closeGoal(habitId, endDate, success) Goal
        -deactivateActiveGoal(habitId) void
        -calculateEndDate(startDate) LocalDate
    }
    
    class HabitRepository {
        JpaRepository~Habit, String~
        findByUserId(userId) List~Habit~
    }
    
    class GoalRepository {
        JpaRepository~Goal, String~
        findByHabitIdAndStatus(habitId, status) Goal
        findByHabitIdOrderByCreatedAtDesc(habitId) List~Goal~
    }
    
    class Habit {
        String id
        String userId
        String name
        LocalDateTime createdAt
    }
    
    class Goal {
        String id
        String habitId
        PeriodType periodType
        int goalLimit
        LocalDate startDate
        LocalDate endDate
        GoalStatus status
        String reward
        String punishment
        LocalDateTime createdAt
    }
    
    class PeriodType {
        <<enumeration>>
        WEEK
    }
    
    class GoalStatus {
        <<enumeration>>
        ACTIVE
        COMPLETED
        FAILED
    }
    
    HabitController --> HabitService
    HabitController --> HabitMapper
    GoalController --> GoalService
    GoalController --> GoalMapper
    HabitService --> HabitRepository
    GoalService --> GoalRepository
    HabitRepository o-- Habit
    GoalRepository o-- Goal
    Goal ..> PeriodType
    Goal ..> GoalStatus
```

### Review Service Components

```mermaid
classDiagram
    class ReviewController {
        -ReviewService reviewService
        -ReviewMapper reviewMapper
        +getWeeklyReview(habitId) Mono~ResponseEntity~
        +closeWeek(habitId) Mono~ResponseEntity~
    }
    
    class ReviewService {
        -WeeklySummaryRepository repository
        -ExternalServiceClient client
        +getWeeklyReview(habitId) Mono~WeeklySummary~
        +closeWeek(habitId) Mono~CloseWeekResult~
        -calculateWeeklySummary(habitId,<br/>weekStart, weekEnd) Mono~WeeklySummary~
    }
    
    class ExternalServiceClient {
        WebClient trackingWebClient
        WebClient habitWebClient
        +getEventsForHabit(habitId, from, to)<br/>Mono~List~
        +getActiveGoal(habitId) Mono~GoalDto~
        +closeGoal(habitId, endDate, success)<br/>Mono~GoalDto~
    }
    
    class WeeklySummaryRepository {
        JpaRepository~WeeklySummary, String~
        findByHabitIdAndWeekStart(habitId, weekStart)<br/>Optional~WeeklySummary~
    }
    
    class WeeklySummary {
        String id
        String habitId
        LocalDate weekStart
        int totalConsumed
        int weeklyLimit
        boolean success
        LocalDate createdAt
    }
    
    class CloseWeekResult {
        int total
        int limit
        boolean success
        int suggestedLimit
    }
    
    ReviewController --> ReviewService
    ReviewController --> ReviewMapper
    ReviewService --> WeeklySummaryRepository
    ReviewService --> ExternalServiceClient
    ExternalServiceClient ..> WebClient
    WeeklySummaryRepository o-- WeeklySummary
    ReviewService ..> CloseWeekResult
```

### API Gateway Configuration

```mermaid
graph LR
    subgraph Routes["Gateway Routes"]
        direction TB
        H[/Habit Service Route/]
        T[/Tracking Service Route/]
        R[/Review Service Route/]
    end
    
    subgraph Predicates["Path Predicates"]
        HP["/api/habits/**"]
        TP["/api/events/**"]
        RP["/api/review/**"]
    end
    
    subgraph Services["Backend Services"]
        HS["habit-service:8081"]
        TS["tracking-service:8082"]
        RS["review-service:8083"]
    end
    
    subgraph CORS["CORS Configuration"]
        C["Global CORS<br/>Allowed Origins: *<br/>Allowed Methods: GET,POST,PUT,DELETE,OPTIONS<br/>Allowed Headers: *<br/>Allow Credentials: true"]
    end
    
    H --> HP
    T --> TP
    R --> RP
    
    HP --> HS
    TP --> TS
    RP --> RS
    
    C -.-> H
    C -.-> T
    C -.-> R
```

## Deployment Architecture

```mermaid
graph TB
    subgraph Docker["Docker Containers"]
        subgraph AG["api-gateway"]
            AGC[Gateway Container<br/>Port 8080]
        end
        
        subgraph HS["habit-service"]
            HSC[Habit Service Container<br/>Port 8081]
            HDB[(PostgreSQL<br/>habit-db)]
        end
        
        subgraph TS["tracking-service"]
            TSC[Tracking Service Container<br/>Port 8082]
            TDB[(PostgreSQL<br/>tracking-db)]
        end
        
        subgraph RS["review-service"]
            RSC[Review Service Container<br/>Port 8083]
            RDB[(PostgreSQL<br/>review-db)]
        end
    end
    
    EXTERNAL[External Clients] -->|Port 8080| AGC
    AGC -->|Internal Network| HSC
    AGC -->|Internal Network| TSC
    AGC -->|Internal Network| RSC
    
    HSC -->|JDBC| HDB
    TSC -->|JDBC| TDB
    RSC -->|JDBC| RDB
    RSC -.->|HTTP/WebClient| HSC
    RSC -.->|HTTP/WebClient| TSC
```

## State Machine Diagram - Goal Lifecycle

```mermaid
stateDiagram-v2
    [*] --> ACTIVE : Goal Created
    
    state ACTIVE {
        track[Tracking Consumption]
        monitor[Monitoring Progress]
    }
    
    ACTIVE --> COMPLETED : Week Closed<br/>Success (total <= limit)
    ACTIVE --> FAILED : Week Closed<br/>Failure (total > limit)
    
    COMPLETED --> [*] : History
    FAILED --> [*] : History
    
    note right of ACTIVE
        - User can log events
        - System tracks consumption
        - Goal is being evaluated
    end note
    
    note right of COMPLETED
        - End date set to closure date
        - Status permanently COMPLETED
        - Appears in history
        - Reward may be given
    end note
    
    note right of FAILED
        - End date set to closure date
        - Status permanently FAILED
        - Appears in history
        - Punishment may apply
    end note
```

## Entity Relationship Diagram - Complete System

```mermaid
erDiagram
    %% Habit Service Entities
    HABITS ||--o{ GOALS : "has many"
    
    HABITS {
        String id PK
        String userId
        String name
        LocalDateTime createdAt
    }
    
    GOALS {
        String id PK
        String habitId FK
        PeriodType periodType
        int goalLimit
        LocalDate startDate
        LocalDate endDate
        GoalStatus status
        String reward
        String punishment
        LocalDateTime createdAt
    }
    
    %% Tracking Service Entities
    CONSUMPTION_EVENTS {
        String id PK
        String habitId FK
        LocalDateTime timestamp
        int amount
    }
    
    %% Review Service Entities
    WEEKLY_SUMMARIES {
        String id PK
        String habitId FK
        LocalDate weekStart
        int totalConsumed
        int weeklyLimit
        boolean success
        LocalDate createdAt
    }
    
    %% Cross-service relationships (logical, not physical)
    GOALS }|..|{ CONSUMPTION_EVENTS : "evaluated against"
    GOALS }|..|{ WEEKLY_SUMMARIES : "results in"
```

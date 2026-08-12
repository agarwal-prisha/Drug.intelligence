# 💊 Drug Intelligence System

> An AI-powered Spring Boot microservice that provides intelligent drug information using RAG (Retrieval-Augmented Generation), vector search, and multi-tier caching.

---

## 📋 Table of Contents

- [Features](#-features)
- [Architecture](#-architecture)
- [Tech Stack](#-tech-stack)
- [Prerequisites](#-prerequisites)
- [Installation](#-installation)
- [Configuration](#-configuration)
- [API Documentation](#-api-documentation)
- [How It Works](#-how-it-works)
- [Performance Optimizations](#-performance-optimizations)
- [Future Enhancements](#-future-enhancements)

---

## 🚀 Features

### Core Capabilities
- **🤖 AI-Powered Drug Information**: Leverages OpenAI GPT models to provide comprehensive, easy-to-understand drug explanations
- **🔍 Semantic Search**: Uses ChromaDB vector database for contextually relevant drug information retrieval
- **📊 RAG Architecture**: Implements Retrieval-Augmented Generation for accurate, source-attributed responses
- **🎯 Fuzzy Search**: Handles typos and approximate drug name matches using Levenshtein distance algorithm
- **⚡ Multi-Tier Caching**: Redis + Spring Cache for lightning-fast response times
- **🔄 Auto Cache Warming**: Preloads frequently accessed data on application startup

### Advanced Features
- **Source Attribution**: Every AI response includes source references for transparency
- **Confidence Scoring**: Provides reliability metrics for each response
- **Chunk-Based Embeddings**: Optimized vector storage for different drug information types
- **Similarity Thresholds**: Configurable relevance filtering for search results

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Client Application                       │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                    DrugIntelligenceController                    │
│                      (REST API Layer)                            │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                   DrugProcessingService                          │
│          (Orchestration & Business Logic)                        │
└──────┬──────────┬──────────┬────────────┬────────────┬──────────┘
       │          │          │            │            │
       ▼          ▼          ▼            ▼            ▼
   ┌──────┐  ┌──────┐  ┌─────────┐  ┌────────┐  ┌──────────┐
   │ RAG  │  │Redis │  │  Fuzzy  │  │ Vector │  │  OpenAI  │
   │Service│ │Cache │  │ Search  │  │ Store  │  │   API    │
   └──────┘  └──────┘  └─────────┘  └────────┘  └──────────┘
       │          │          │            │            │
       ▼          ▼          ▼            ▼            ▼
   ┌──────────────────────────────────────────────────────────┐
   │             External Data Sources                         │
   │  MongoDB  │  ChromaDB  │  Redis  │  OpenAI API            │
   └──────────────────────────────────────────────────────────┘
```

### Component Breakdown

#### **Controller Layer**
- `DrugIntelligenceController`: REST endpoints for drug and symptom queries

#### **Service Layer**
- `DrugProcessingService`: Main orchestration service
- `RAGService`: Manages Retrieval-Augmented Generation pipeline
- `VectorStoreService`: Handles ChromaDB embeddings and semantic search
- `FuzzySearchService`: Implements approximate string matching
- `RedisCacheService`: Manages Redis caching operations
- `PromptService`: Handles AI prompt generation and completion
- `PreWarmingService`: Initializes cache on startup

#### **Data Layer**
- MongoDB: Primary drug information storage
- ChromaDB: Vector embeddings for semantic search
- Redis: High-speed caching layer

---

## 🛠️ Tech Stack

### Backend Framework
- **Spring Boot 3.x** - Core application framework
- **Spring Web** - REST API development
- **Spring Data MongoDB** - NoSQL data persistence
- **Spring Cache** - Declarative caching support
- **Spring AI** - AI integration framework

### AI & ML
- **OpenAI GPT-4** - Language model for drug explanations
- **ChromaDB** - Vector database for semantic search
- **Spring AI Vector Store** - Embedding management

### Caching & Performance
- **Redis** - In-memory data store
- **Spring Cache Abstraction** - Unified caching interface
- **Cache Warming** - Preloading strategy

### Data & Search
- **MongoDB** - Document database
- **Levenshtein Distance** - Fuzzy string matching algorithm

### Utilities
- **Lombok** - Reduces boilerplate code
- **SLF4J + Logback** - Logging framework

---

## 📦 Prerequisites

Before running this application, ensure you have:

- **Java 17+** ([Download](https://adoptium.net/))
- **Maven 3.6+** ([Download](https://maven.apache.org/download.cgi))
- **MongoDB 4.4+** ([Download](https://www.mongodb.com/try/download/community))
- **Redis 6.0+** ([Download](https://redis.io/download))
- **ChromaDB** ([Installation Guide](https://docs.trychroma.com/getting-started))
- **OpenAI API Key** ([Get Key](https://platform.openai.com/api-keys))

---

## 🔧 Installation

### 1. Clone the Repository
```bash
git clone https://github.com/vineela-creates/drug-intelligence-system.git
cd drug-intelligence-system
```

### 2. Configure Application Properties
Create `application.yml` in `src/main/resources/`:

```yaml
spring:
  application:
    name: drug-intelligence-system
  
  data:
    mongodb:
      uri: mongodb://localhost:27017/drug_intelligence
      database: drug_intelligence
  
  data:
    redis:
      host: localhost
      port: 6379
      timeout: 60000
  
  cache:
    type: redis
    redis:
      time-to-live: 86400000  # 24 hours in milliseconds

  ai:
    openai:
      api-key: ${OPENAI_API_KEY}  # Set as environment variable
      chat:
        options:
          model: gpt-4-turbo-preview
          temperature: 0.7
          max-tokens: 2000

# ChromaDB Configuration
chroma:
  host: localhost
  port: 8000
  collection:
    name: drug_info

# Logging
logging:
  level:
    com.vsridha.drugintelligence: DEBUG
    org.springframework.cache: DEBUG
    org.springframework.ai: DEBUG
```

### 3. Set Environment Variables
```bash
export OPENAI_API_KEY="your-openai-api-key"
export MONGODB_URI="mongodb://localhost:27017/drug_intelligence"
export REDIS_HOST="localhost"
export CHROMA_HOST="localhost"
```

### 4. Start External Services

**Start MongoDB:**
```bash
mongod --dbpath /path/to/data/db
```

**Start Redis:**
```bash
redis-server
```

**Start ChromaDB:**
```bash
# Using Docker
docker run -p 8000:8000 chromadb/chroma

# OR using pip
pip install chromadb
chroma run --path /db_path
```

### 5. Build and Run
```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# OR run the JAR
java -jar target/drug-intelligence-system-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

---

## ⚙️ Configuration

### Cache Configuration
```yaml
spring:
  cache:
    cache-names:
      - drug_info       # Individual drug information cache
      - drug_query      # Search query results cache
    redis:
      time-to-live: 86400000  # 24 hours
```

### Vector Store Configuration
```yaml
chroma:
  host: localhost
  port: 8000
  collection:
    name: drug_info
  similarity:
    threshold: 0.7      # Minimum similarity score (0-1)
    top_k: 5            # Number of results to return
```

### Fuzzy Search Configuration
Modify in `FuzzySearchService.java`:
```java
private static final double DEFAULT_SIMILARITY_THRESHOLD = 0.70;  // 70% match required
private static final int DEFAULT_MAX_RESULTS = 1;
```

---

## 📡 API Documentation

### Base URL
```
http://localhost:8080/api/drugs
```

### Endpoints

#### 1. Get Drug Information
Retrieves comprehensive drug information using AI-enhanced RAG.

**Request:**
```http
GET /api/drugs/explainDrug?drugName=aspirin
```

**Response:**
```json
{
  "drugName": "Aspirin",
  "genericName": "Acetylsalicylic Acid",
  "brandNames": ["Bayer", "Ecotrin", "Bufferin"],
  "description": "Aspirin is a nonsteroidal anti-inflammatory drug (NSAID) used to reduce pain, fever, and inflammation...",
  "uses": "Pain relief, fever reduction, anti-inflammatory, cardiovascular protection...",
  "medicalDisclaimer": "This information is for educational purposes only. Consult healthcare professionals for medical advice.",
  "sideEffects": "Common: stomach upset, heartburn. Serious: bleeding, allergic reactions...",
  "indications": "Headaches, muscle pain, arthritis, fever, heart attack prevention...",
  "sources": [
    {
      "drugName": "Aspirin",
      "source": "Kaggle Dataset",
      "chunkType": "GENERAL_INFO",
      "relevanceScore": 0.85,
      "contentSnippet": "Drug: Aspirin. Medical condition: Pain relief with Description: Reduces inflammation..."
    }
  ],
  "confidenceScore": 0.85
}
```

**Status Codes:**
- `200 OK` - Success
- `404 NOT FOUND` - Drug not found
- `500 INTERNAL SERVER ERROR` - Server error

#### 2. Clear All Drug Cache
Evicts all cached drug information.

**Request:**
```http
DELETE /api/drugs/redis/evict/allDrugs
```

**Response:**
```json
"Deleted cache"
```

**⚠️ Note:** This endpoint should be secured in production with authentication.

#### 3. Clear Query Cache
Evicts all cached search queries.

**Request:**
```http
DELETE /api/drugs/redis/evict/drug_query
```

**Response:**
```json
"Deleted query cache"
```

---

## 🔍 How It Works

### RAG Pipeline Flow

```
1. User Query → "What is aspirin used for?"
           ↓
2. Fuzzy Search → Finds closest drug name match
           ↓
3. Cache Check → Checks Redis for existing result
           ↓
4. Vector Search → Retrieves relevant context from ChromaDB
           ↓
5. Context Building → Assembles information from top 5 matches
           ↓
6. Prompt Generation → Creates structured prompt for OpenAI
           ↓
7. AI Completion → GPT-4 generates comprehensive response
           ↓
8. Response Parsing → Extracts structured fields using regex
           ↓
9. Source Attribution → Adds references and confidence scores
           ↓
10. Cache & Return → Stores in Redis and returns to user
```

### Caching Strategy

**Three-Layer Caching:**

1. **Spring Cache (L1)**: Method-level caching with `@Cacheable`
2. **Redis Cache (L2)**: Distributed cache for drug entities
3. **Pre-warming (L3)**: Startup cache loading

**Cache Keys:**
- `drug_info:{drugName}` - Individual drug information
- `drug_query:{query}` - Search query results
- `drug:name:{drugName}` - Redis entity cache
- `drug:all` - All drugs list

**TTL:** 24 hours (configurable)

### Fuzzy Search Algorithm

Uses **Levenshtein Distance** to handle typos:

```
Input: "aspirn" (missing 'i')
       ↓
Calculate distance from all drug names
       ↓
Find: "aspirin" - distance: 1, similarity: 85%
       ↓
Threshold: 70% → MATCH ✓
```

**Similarity Formula:**
```
similarity = 1.0 - (distance / max_length)
```

---

## ⚡ Performance Optimizations

### 1. Cache Warming
```java
@PostConstruct
public void cacheAllDrugs() {
    // Loads all drugs into Redis on startup
    cacheWarmService.prewarmDrugs();
}
```

### 2. Async Processing
```java
CompletableFuture.runAsync(() -> {
    cacheService.cacheAllDrugsByName(allDrugs);
});
```

### 3. Vector Store Optimization
- **Chunking Strategy**: Splits drug data into semantic chunks
- **Similarity Threshold**: Filters low-relevance results (70%+)
- **Top-K Limiting**: Returns only 5 most relevant results

### 4. Database Indexing
Ensure MongoDB indexes:
```javascript
db.drugInfo.createIndex({ "drugName": 1 })
db.drugInfo.createIndex({ "genericName": 1 })
db.drugInfo.createIndex({ "medicalCondition": 1 })
```

---

## 🎯 Use Cases

1. **Healthcare Applications**: Provide patients with easy-to-understand drug information
2. **Medical Chatbots**: Power conversational interfaces with accurate drug data
3. **Pharmacy Systems**: Quick drug lookup with typo tolerance
4. **Medical Education**: AI-generated explanations for students
5. **Drug Discovery**: Semantic search across drug databases

---

## 🐛 Troubleshooting

### Common Issues

**1. ChromaDB Connection Error**
```
Error: Failed to connect to ChromaDB at localhost:8000
Solution: Ensure ChromaDB is running on port 8000
```

**2. OpenAI API Rate Limit**
```
Error: Rate limit exceeded for API key
Solution: 
- Check your OpenAI usage limits
- Implement request throttling
- Use caching to reduce API calls
```

**3. Redis Connection Timeout**
```
Error: Unable to connect to Redis server
Solution:
- Verify Redis is running: redis-cli ping
- Check redis.conf for bind address
- Adjust spring.data.redis.timeout
```

**4. MongoDB Connection Failed**
```
Error: MongoTimeoutException
Solution:
- Start MongoDB: mongod --dbpath /data/db
- Check connection URI in application.yml
```

---

## 🚀 Future Enhancements

### Planned Features

- [ ] **Multi-language Support** - I18n for global usage
- [ ] **Drug Interaction Checker** - Alert on dangerous combinations
- [ ] **Prescription Integration** - OCR for prescription parsing
- [ ] **GraphQL API** - Flexible query interface

---

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

### Coding Standards
- Follow Java naming conventions
- Write meaningful commit messages
- Add JavaDoc for public methods
- Include unit tests for new features
- Update documentation for API changes

---

## 👥 Author

**Vineela Sridhara**
- GitHub: [@vineela-creates](https://github.com/vineela-creates)
---

## 🙏 Acknowledgments

- **Spring AI Team** - For excellent AI integration framework
- **ChromaDB** - For powerful vector database
- **OpenAI** - For GPT models
- **Kaggle** - For drug information dataset

---


<div align="center">

**⭐ Star this repository if you find it helpful!**

Made with ❤️ by Vineela Sridhara


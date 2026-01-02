# AI-Powered Career Recommendations Feature

## Overview
An AI-powered career recommendation system that analyzes user data (resume, quiz results, job applications) to generate personalized career path and skill suggestions. Recommendations are stored in MySQL and displayed in a comprehensive Career Analytics Dashboard.

## Features Implemented

### 1. **AI Recommendation Engine**
- Analyzes user quiz results (scores, feedback, tips)
- Analyzes job applications (applied roles, tech stacks)
- Analyzes resume data (if uploaded)
- Generates personalized recommendations based on multiple factors

### 2. **Recommendation Types**
- **Job Roles**: Recommended job positions based on profile match
- **Skills**: Recommended skills to learn/improve
- **Career Paths**: Suggested career trajectories
- **Courses**: Recommended training (extensible)
- **Certifications**: Recommended certifications (extensible)

### 3. **Career Analytics Dashboard**
- User statistics (quiz attempts, applications, recommendations)
- Recommendation summary by type
- Detailed recommendation cards with:
  - Match scores and confidence levels
  - Reasoning for each recommendation
  - Skills required
  - Priority indicators
- Mark recommendations as viewed
- Remove recommendations
- Generate new recommendations on demand

### 4. **Data Storage**
- All recommendations stored in MySQL
- Recommendations expire after 30 days
- Track viewed/unviewed status
- Priority and confidence scoring

## Technical Implementation

### Backend Components

#### 1. **CareerRecommendation Entity** (`CareerRecommendation.java`)
- Stores recommendation data
- Fields: type, title, description, skills, category, confidence score, priority, reasoning
- Relationships: Many-to-One with User
- Expiration tracking

#### 2. **CareerRecommendationRepository** (`CareerRecommendationRepository.java`)
- JPA repository with custom queries
- Find by user, type, active recommendations
- Count unviewed recommendations

#### 3. **AIRecommendationService** (`AIRecommendationService.java`)
- Core AI logic for generating recommendations
- Analyzes user profile:
  - Quiz attempts and scores
  - Job applications and tech stacks
  - Resume data (if available)
- Generates recommendations:
  - Job role matching based on profile
  - Skill recommendations based on trends
  - Career path suggestions
- Scoring algorithm:
  - Match score calculation
  - Priority assignment
  - Confidence scoring

#### 4. **CareerAnalyticsController** (`CareerAnalyticsController.java`)
- `/career/analytics` - Dashboard view
- `/career/generate` - Generate recommendations
- `/career/recommendations/{id}/view` - Mark as viewed
- `/career/recommendations/{id}/delete` - Remove recommendation

### Frontend Components

#### 1. **Career Analytics Dashboard** (`career_analytics.html`)
- User statistics cards
- Recommendation summary
- Grouped recommendations by type
- Interactive cards with actions
- Responsive design

#### 2. **User Dashboard Integration**
- Added "Career Analytics" button
- Quick access to recommendations

## AI Algorithm Details

### User Profile Analysis
1. **Quiz Analysis**:
   - Average quiz score
   - Number of quiz attempts
   - Skills extracted from quiz feedback

2. **Application Analysis**:
   - Number of applications
   - Applied job profiles
   - Applied tech stacks

3. **Resume Analysis**:
   - Resume availability
   - Skills extraction (extensible for PDF parsing)

4. **Experience Level Estimation**:
   - Based on quiz scores and application count
   - Junior (1), Mid-level (3), Senior (5)

### Recommendation Generation

#### Job Role Recommendations
- Match score calculation:
  - Tech stack overlap (40%)
  - Quiz performance (30%)
  - Experience level match (30%)
- Top 5 matches recommended
- Confidence score: 0.0 to 1.0

#### Skill Recommendations
- Based on applied tech stacks
- Popular complementary skills
- High-demand skills
- Priority scoring (1-10)

#### Career Path Recommendations
- Determined by dominant tech stack
- Paths: Backend, Frontend, Data Science, DevOps, Full Stack
- Includes reasoning and required skills

## Database Schema

### `career_recommendations` Table
```sql
CREATE TABLE career_recommendations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type VARCHAR(30) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(2000),
    skills VARCHAR(500),
    category VARCHAR(200),
    confidence_score DOUBLE NOT NULL,
    priority INT NOT NULL,
    reasoning VARCHAR(500),
    created_at DATETIME NOT NULL,
    expires_at DATETIME NOT NULL,
    viewed BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

## Usage

### For Users:
1. **Upload Resume** (optional but recommended)
2. **Take Quizzes** to demonstrate skills
3. **Apply to Jobs** to show interests
4. **Visit Career Analytics Dashboard**
5. **Click "Generate Recommendations"**
6. **View personalized recommendations**
7. **Mark as viewed or remove**

### For Developers:
- Extend `AIRecommendationService` to integrate OpenAI API
- Add PDF resume parsing for better skill extraction
- Add more recommendation types
- Enhance scoring algorithms
- Add recommendation history tracking

## API Endpoints

- `GET /career/analytics` - View dashboard
- `POST /career/generate` - Generate recommendations
- `POST /career/recommendations/{id}/view` - Mark as viewed
- `POST /career/recommendations/{id}/delete` - Remove recommendation

## Future Enhancements

1. **OpenAI Integration**: Use GPT models for more sophisticated recommendations
2. **Resume Parsing**: Extract skills from PDF resumes
3. **Learning Paths**: Suggest courses and certifications
4. **Market Trends**: Incorporate job market data
5. **Collaborative Filtering**: Recommend based on similar users
6. **Real-time Updates**: Auto-generate recommendations on new data
7. **Export Recommendations**: PDF/Email export
8. **Recommendation History**: Track recommendation effectiveness

## Security

- All endpoints require authentication
- Users can only view/modify their own recommendations
- Recommendations expire after 30 days
- Data privacy maintained

## Testing

To test the feature:
1. Login as a user
2. Upload a resume (optional)
3. Take some quizzes
4. Apply to a few jobs
5. Navigate to Career Analytics Dashboard
6. Click "Generate Recommendations"
7. View personalized recommendations

## Files Created/Modified

### New Files:
- `src/main/java/com/sarthakab/jobportal/model/CareerRecommendation.java`
- `src/main/java/com/sarthakab/jobportal/repository/CareerRecommendationRepository.java`
- `src/main/java/com/sarthakab/jobportal/service/AIRecommendationService.java`
- `src/main/java/com/sarthakab/jobportal/CareerAnalyticsController.java`
- `src/main/resources/templates/career_analytics.html`
- `AI_CAREER_RECOMMENDATIONS.md`

### Modified Files:
- `src/main/java/com/sarthakab/jobportal/config/SecurityConfig.java`
- `src/main/resources/templates/dashboard_user.html`
- `src/main/resources/static/css/styles.css`


# Voice-Based Job Search Feature

## Overview
A voice-based job search feature has been integrated into the Job Portal application using the Web Speech API. Users can now search for jobs by speaking job titles, locations, or descriptions.

## Features Implemented

### 1. **Voice Recognition**
- Click the microphone icon to start voice recognition
- Speak job titles, locations, or descriptions
- Automatic search execution after voice input
- Visual feedback during listening (pulsing red mic icon)

### 2. **Search Functionality**
- Search by job title/profile
- Search by location
- Search by description
- Case-insensitive search
- Partial matching support

### 3. **User Interface**
- Modern search bar with mic icon
- Real-time voice status indicator
- Search results counter
- Clear search option
- Responsive design for mobile devices

## How to Use

### Voice Search:
1. Navigate to "View All Jobs" page
2. Click the **microphone icon** (🎤) next to the search bar
3. **Allow microphone access** when prompted by the browser
4. **Speak** your search query (e.g., "Java developer", "New York", "remote jobs")
5. The search will **automatically execute** after you finish speaking
6. Results will be displayed immediately

### Text Search:
1. Type your search query in the search bar
2. Press **Enter** or click the **search icon** (🔍)
3. Results will be filtered and displayed

## Technical Implementation

### Backend Changes

#### 1. **JobRepo.java** - Added search methods:
- `searchJobs(String query)` - General search across profile, location, and description
- `searchJobsByProfileAndLocation(String profile, String location)` - Specific search
- `findByPostProfileContainingIgnoreCase(String profile)` - Profile search
- `findByLocationContainingIgnoreCase(String location)` - Location search

#### 2. **JobService.java** - Added service methods:
- `searchJobs(String query)` - Service layer for general search
- `searchJobsByProfileAndLocation(String profile, String location)` - Service layer for specific search

#### 3. **JobController.java** - Updated endpoint:
- Modified `viewAllJobs()` to accept search parameters
- Supports both general search and specific profile/location search
- Returns filtered results based on query

### Frontend Changes

#### 1. **viewalljobs.html** - Added:
- Search bar with input field
- Microphone button with SVG icon
- Search button with search icon
- Voice status indicator
- Search results info display
- Web Speech API JavaScript implementation

#### 2. **styles.css** - Added styles for:
- Search container and input wrapper
- Microphone button with listening animation
- Voice status display
- Search results info
- Responsive design for mobile

## Web Speech API Integration

### Browser Support:
- ✅ Chrome/Edge (Chromium-based)
- ✅ Safari (with webkit prefix)
- ⚠️ Firefox (limited support)
- ⚠️ Opera (Chromium-based)

### Features:
- **Automatic language detection** (set to en-US)
- **Error handling** for microphone permissions
- **Visual feedback** during listening
- **Auto-submit** after voice input
- **Stop button** to cancel listening

### Error Handling:
- Microphone permission denied
- No microphone found
- No speech detected
- Browser compatibility issues

## Example Voice Commands

Users can say:
- "Java developer"
- "Software engineer in New York"
- "Remote jobs"
- "Python developer"
- "Full stack developer in San Francisco"
- "React developer"

## Security & Privacy

- **Microphone access** is requested only when the mic button is clicked
- **No audio is stored** - only the transcribed text is used
- **Client-side processing** - voice recognition happens in the browser
- **HTTPS recommended** - Web Speech API works best over HTTPS

## Future Enhancements

Possible improvements:
1. Multi-language support
2. Voice command parsing (e.g., "jobs in New York" vs "Java developer")
3. Search history
4. Voice feedback for search results
5. Advanced filtering via voice commands

## Testing

To test the feature:
1. Open the application in Chrome or Edge
2. Navigate to `/viewalljobs`
3. Click the microphone icon
4. Allow microphone access
5. Speak a job title or location
6. Verify results are displayed

## Troubleshooting

### Microphone not working:
- Check browser permissions (Settings > Privacy > Microphone)
- Ensure HTTPS connection (required for some browsers)
- Try a different browser (Chrome recommended)
- Check microphone hardware connection

### Voice recognition not accurate:
- Speak clearly and at a normal pace
- Reduce background noise
- Check microphone quality
- Try rephrasing your query

### Search not working:
- Check backend logs for errors
- Verify database connection
- Ensure jobs exist in the database
- Check browser console for JavaScript errors


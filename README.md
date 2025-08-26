# Engineering Learning Path (ELP)

A modern, comprehensive platform for free engineering education courses built with Java Servlets, HTML5, CSS3, and JavaScript.

## 🚀 Features

- **User Authentication**: Secure signup, login, and password reset functionality
- **Course Management**: Browse courses by engineering branches and difficulty levels
- **Modern UI/UX**: Beautiful, responsive design with smooth animations
- **Session Management**: Secure user sessions with automatic timeout
- **Database Integration**: MySQL database with proper schema design
- **RESTful API**: Clean servlet-based API endpoints

## 🛠️ Technology Stack

- **Backend**: Java Servlets, JDBC
- **Frontend**: HTML5, CSS3, JavaScript (ES6+)
- **Database**: MySQL 8.0+
- **Build Tool**: Maven
- **Server**: Apache Tomcat 9.0+

## 📁 Project Structure

```
EngineeringLearningPath/
├── src/
│   └── main/
│       ├── java/com/elp/
│       │   ├── dao/           # Data Access Objects
│       │   ├── filter/        # Servlet filters
│       │   ├── model/         # Data models
│       │   ├── servlet/       # HTTP servlets
│       │   └── util/          # Utility classes
│       └── resources/
│           └── database.properties
├── web/
│   ├── css/                   # Stylesheets
│   ├── js/                    # JavaScript files
│   ├── WEB-INF/
│   │   ├── web.xml           # Servlet configuration
│   │   └── lib/              # Dependencies
│   └── *.html                # HTML pages
├── database/                  # Database scripts
├── pom.xml                   # Maven configuration
└── README.md
```

## 🚀 Getting Started

### Prerequisites

- Java 11 or higher
- MySQL 8.0 or higher
- Apache Tomcat 9.0 or higher
- Maven 3.6 or higher

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd EngineeringLearningPath
   ```

2. **Set up the database**
   ```bash
   # Create database and tables
   mysql -u root -p < database/schema.sql
   
   # Insert sample data (optional)
   mysql -u root -p elp_db < database/sample_data.sql
   ```

3. **Configure database connection**
   - Edit `src/main/resources/database.properties`
   - Update database URL, username, and password

4. **Build the project**
   ```bash
   mvn clean package
   ```

5. **Deploy to Tomcat**
   - Copy the generated WAR file to Tomcat's webapps directory
   - Start Tomcat server
   - Access the application at `http://localhost:8080/elp`

### Database Configuration

The application uses the following database structure:

- **users**: User accounts and authentication
- **branches**: Engineering disciplines
- **courses**: Course information and metadata
- **user_sessions**: Active user sessions

## 🔐 Authentication Endpoints

- `POST /auth/signup` - User registration
- `POST /auth/login` - User login
- `POST /auth/logout` - User logout
- `POST /auth/forgot-password` - Password reset request
- `POST /auth/reset-password` - Password reset
- `GET /auth/profile` - Get user profile
- `PUT /auth/profile` - Update user profile

## 🎨 Design Features

- **Modern Color Scheme**: Professional engineering-focused palette
- **Responsive Layout**: Mobile-first design approach
- **Smooth Animations**: CSS transitions and JavaScript animations
- **Interactive Elements**: Hover effects and micro-interactions
- **Accessibility**: ARIA labels and keyboard navigation support

## 📱 Responsive Design

The application is fully responsive and works on:
- Desktop computers
- Tablets
- Mobile phones
- All modern web browsers

## 🔧 Customization

### Adding New Engineering Branches

1. Add branch data to the database
2. Update the frontend branch selection options
3. Add corresponding CSS styling

### Adding New Course Types

1. Extend the Course model
2. Update the database schema
3. Modify the frontend course display

## 🚀 Deployment

### Production Deployment

1. **Environment Setup**
   - Set production database credentials
   - Configure HTTPS
   - Set up proper logging

2. **Performance Optimization**
   - Enable GZIP compression
   - Configure caching headers
   - Optimize database queries

3. **Security**
   - Enable HTTPS
   - Configure security headers
   - Set up rate limiting

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the documentation

## 🔄 Version History

- **v1.0.0** - Initial release with core functionality
- **v1.1.0** - Enhanced UI/UX and responsive design
- **v1.2.0** - Improved authentication and session management

## 📊 Project Status

- ✅ Core functionality implemented
- ✅ User authentication system
- ✅ Course management
- ✅ Modern responsive design
- ✅ Database integration
- 🔄 Additional features in development
- 📋 Performance optimization planned

---

**Built with ❤️ for the engineering community**
"# ELP" 

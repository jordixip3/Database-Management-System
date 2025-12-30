# Database Management Application

A comprehensive Java web application for managing business operations including providers, products, resellers, payrolls, and accountability with rich analytics dashboards.

## Features

- 🔐 **User Authentication**: Secure login with role-based access control (Admin/Regular users)
- 📊 **Analytics Dashboard**: Real-time insights with interactive charts and graphs
- 💼 **Business Management**: Manage providers, products, resellers, and categories
- 💰 **Financial Tracking**: Track transactions, payrolls, and accountability
- 📈 **Data Visualization**: Bar charts, pie charts, line graphs with filtering options
- 🎨 **Modern UI**: Beautiful dark theme with glassmorphism effects
- 🐳 **Docker Support**: Easy deployment with Docker and Tomcat

## Technology Stack

- **Backend**: Java 11, JAX-RS (Jersey), SQLite
- **Frontend**: HTML5, CSS3, JavaScript, Chart.js
- **Build Tool**: Maven
- **Server**: Apache Tomcat 9
- **Database**: SQLite with JDBC
- **Security**: BCrypt password hashing, session-based authentication

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- Docker (optional, for containerized deployment)

## Quick Start

### Local Development

1. **Clone the repository**
   ```bash
   cd database-management-app
   ```

2. **Build the application**
   ```bash
   mvn clean package
   ```

3. **Deploy to Tomcat**
   - Copy `target/database-management-app.war` to your Tomcat `webapps` directory
   - Start Tomcat
   - Access the application at `http://localhost:8080/database-management-app`

### Docker Deployment

1. **Build the Docker image**
   ```bash
   docker build -t database-management-app .
   ```

2. **Run the container**
   ```bash
   docker run -d -p 8080:8080 \
     -v $(pwd)/data:/root \
     --name dbmanager \
     database-management-app
   ```

3. **Access the application**
   - Open your browser and navigate to `http://localhost:8080/database-management-app`

### Using Docker Compose

```bash
docker-compose up -d
```

## Default Credentials

- **Username**: `admin`
- **Password**: `admin123`

> ⚠️ **Important**: Change the default password after first login in production environments.

## Project Structure

```
database-management-app/
├── src/
│   ├── main/
│   │   ├── java/com/dbmanager/
│   │   │   ├── model/          # Entity classes
│   │   │   ├── dao/            # Data Access Objects
│   │   │   ├── service/        # Business logic
│   │   │   ├── api/            # REST API endpoints
│   │   │   └── util/           # Utility classes
│   │   ├── resources/
│   │   │   └── database.sql    # Database schema
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       ├── css/            # Stylesheets
│   │       ├── js/             # JavaScript files
│   │       └── *.html          # HTML pages
│   └── test/                   # Unit tests
├── pom.xml                     # Maven configuration
├── Dockerfile                  # Docker configuration
├── docker-compose.yml          # Docker Compose configuration
└── README.md
```

## API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout
- `GET /api/auth/session` - Get current session

### Transactions
- `GET /api/transactions` - Get all transactions
- `GET /api/transactions/range?start={date}&end={date}` - Get transactions by date range
- `POST /api/transactions` - Create new transaction
- `PUT /api/transactions/{id}` - Update transaction
- `DELETE /api/transactions/{id}` - Delete transaction

## Database Schema

The application uses SQLite with the following main tables:

- **users**: User accounts with role-based access
- **providers**: Supplier/vendor information
- **products**: Product catalog with categories
- **product_categories**: Product categorization
- **resellers**: Reseller details
- **payrolls**: Employee payroll records
- **accountability**: Financial accountability records
- **transactions**: Buy/sell order tracking

## Development

### Running Tests
```bash
mvn test
```

### Building WAR file
```bash
mvn clean package
```

The WAR file will be generated in `target/database-management-app.war`

## Features in Detail

### Dashboard
- Real-time statistics (revenue, products, transactions, providers)
- Interactive charts powered by Chart.js
- Date range filtering (day, week, month, all time)
- Transaction trends visualization
- Revenue distribution analysis
- Sales by category breakdown
- Buy vs Sell order comparison

### User Management
- Admin users can manage all users
- Regular users have read-only access to sensitive data
- Secure password storage with BCrypt

### Transaction Management
- Track buy and sell orders
- Link transactions to products, providers, and resellers
- Status tracking (Pending, Completed, Cancelled)
- Date-based filtering and reporting

## Security Considerations

- Passwords are hashed using BCrypt
- Session-based authentication
- HTTP-only cookies
- Role-based access control
- SQL injection prevention through prepared statements

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## License

This project is licensed under the MIT License.

## Support

For issues and questions, please open an issue in the repository.

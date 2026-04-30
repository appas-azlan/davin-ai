# Katalon Studio Web UI Automation Framework

A robust, scalable, and maintainable web UI automation framework built with Katalon Studio following the **Page Object Model (POM)** design pattern and industry best practices.

## Project Structure

```
katalon-web-automation/
|-- Test Cases/
|   |-- Smoke/                    # Smoke test cases
|   |-- Regression/               # Regression test cases
|   |-- DataDriven/               # Data-driven test cases
|-- Test Suites/                  # Test suite definitions
|-- Test Suites Collections/      # Parallel execution collections
|-- Object Repository/
|   |-- Pages/
|       |-- LoginPage/            # Login page object repository
|       |-- HomePage/             # Home page object repository
|       |-- DashboardPage/        # Dashboard page object repository
|       |-- CommonElements/       # Shared/common UI elements
|-- Keywords/
|   |-- com/katalon/
|       |-- base/                 # Base page class
|       |-- utils/                # Utility classes
|       |-- keywords/             # Custom keywords
|       |-- listeners/            # Test listeners
|-- Include/
|   |-- config/                   # Configuration files
|   |-- scripts/groovy/           # Groovy source files
|-- Test Data/                    # Test data files (CSV, Excel)
|-- Reports/                      # Test execution reports
|-- Logs/                         # Execution logs
|-- Profiles/                     # Execution profiles
|-- Drivers/                      # WebDriver binaries
```

## Key Components

### Base Page (`BasePage.groovy`)
Provides reusable methods for web element interactions:
- Click, type, select, hover, drag-and-drop
- Smart waits (explicit, fluent)
- Element state verification (visible, enabled, present)
- Screenshot capture on failure
- JavaScript execution helpers
- iframe and window/tab handling

### Utility Classes
- **BrowserManager.groovy** - Browser lifecycle management, multi-browser support
- **WaitUtils.groovy** - Explicit and fluent wait utilities
- **LoggerUtils.groovy** - Structured logging with file and console output
- **ReportUtils.groovy** - Custom reporting with screenshots and step details
- **DataUtils.groovy** - Test data loading from CSV/Excel/JSON
- **ConfigManager.groovy** - Environment-aware configuration management

### Object Repository (POM)
Each page/component has its own Object Repository folder with locators defined as Katalon Test Objects. Pages include:
- `LoginPage` - Authentication elements
- `HomePage` - Main navigation and content
- `DashboardPage` - Dashboard widgets and controls
- `CommonElements` - Shared components (header, footer, modals)

### Custom Keywords
- **LoginKeywords.groovy** - Login/logout operations
- **NavigationKeywords.groovy** - Page navigation helpers
- **ValidationKeywords.groovy** - Data and UI validation

### Test Listeners
- **TestListener.groovy** - Hooks for setup/teardown, screenshot on failure, reporting

## Execution Profiles

| Profile    | Description                        |
|------------|------------------------------------|
| `default`  | Local Chrome execution             |
| `staging`  | Staging environment configuration  |
| `production` | Production environment (read-only) |

## Parallel Execution

The framework supports parallel test execution via **Test Suite Collections**:
- `ParallelSuiteCollection.ts` - Runs test suites across multiple browsers simultaneously
- Configurable thread count and browser combinations
- Thread-safe utilities and data handling

## Getting Started

1. **Prerequisites**: Install [Katalon Studio](https://katalon.com/katalon-studio) (v8.0+)
2. **Open Project**: File > Open Project > Select this project directory
3. **Configure Profile**: Update execution profiles with your environment URLs
4. **Run Tests**:
   - Single suite: Right-click a Test Suite > Run
   - Parallel: Right-click a Test Suite Collection > Execute

## Configuration

Edit `Include/config/config.properties` to set:
- Base URL for target application
- Browser preferences
- Timeout values
- Screenshot and reporting settings

## Reports

Reports are generated automatically after each execution in the `Reports/` directory. Custom reporting includes:
- HTML reports with pass/fail summary
- Screenshots on test failure
- Step-by-step execution logs
- Execution time metrics

## Best Practices Followed

- Page Object Model (POM) design pattern
- DRY (Don't Repeat Yourself) principle
- Single Responsibility Principle for keywords
- Environment-based configuration management
- Centralized logging and reporting
- Explicit waits over implicit waits
- Data-driven testing support
- Cross-browser compatibility
- Thread-safe parallel execution

## Test Structure

Tests follow the **Arrange-Act-Assert (AAA)** pattern for clarity and maintainability:

- **Arrange**: Set up test data, mocks, and expectations.
- **Act**: Execute the method under test.
- **Assert**: Verify the results and interactions.

### Key Concepts
- **Mocking**: Uses @MockitoBean to mock the repository, isolating the service from external dependencies (e.g., DB).
- **Verification**: verify() ensures the service interacts with mocks as expected.
- **Assertions**: Uses assertEquals for field-by-field checks.
- **Spring Integration**: @SpringBootTest loads the context for dependency injection, matching the project's integration test style.

### Running Tests
- Run all tests: `mvn test`
- Run specific class: `mvn test -Dtest=ReservationServiceTest`
- IDE: Right-click and run in your editor.

### Best Practices
- Keep tests focused on one behavior.
- Use descriptive method names (e.g., **should...**).
- Mock external deps to avoid flaky tests.
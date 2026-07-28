-- Sample MVP knowledge graph: basic calculus, ~6 concepts.
-- Extend this to 15-20 concepts once the core loop is verified end-to-end.
--
-- Dev-only: lives under db/migration/dev, which only application-dev.yml
-- adds to spring.flyway.locations, so this never runs against prod.
--
-- Previously loaded via data.sql + spring.sql.init.mode=always +
-- spring.jpa.defer-datasource-initialization=true. That combination, on top
-- of Flyway, made Spring Boot wire an extra dependsOn between the SQL
-- initializer and entityManagerFactory that collided with Flyway's own
-- dependsOn on entityManagerFactory, producing "Circular depends-on
-- relationship between 'flyway' and 'entityManagerFactory'" whenever the
-- full application context started (e.g. `mvnw spring-boot:run`). Flyway
-- migrations don't have that problem, so seed data lives here instead --
-- see docs/DATABASE_MIGRATIONS.md.

INSERT INTO concepts (name, description, difficulty, common_misconception, subject) VALUES
('slope_of_a_line', 'The rate of change between two points on a line.', 'EASY', 'Confusing rise/run order.', 'calculus'),
('limits', 'The value a function approaches as the input approaches some point.', 'EASY', 'Believing a limit requires the function to be defined at that point.', 'calculus'),
('derivatives', 'The instantaneous rate of change of a function.', 'MEDIUM', 'Thinking the derivative is just the slope of the original function, not a new function.', 'calculus'),
('chain_rule', 'Differentiating composite functions.', 'MEDIUM', 'Forgetting to multiply by the derivative of the inner function.', 'calculus'),
('recursion', 'A function that calls itself to solve smaller subproblems.', 'MEDIUM', 'Forgetting the base case, causing infinite recursion.', 'programming'),
('dynamic_programming', 'Solving problems by combining solutions to overlapping subproblems.', 'HARD', 'Not recognizing overlapping subproblems and re-deriving from scratch.', 'programming');

-- Prerequisite edges (concept_id -> prerequisite_id), matching insert order above (1-6)
INSERT INTO concept_prerequisites (concept_id, prerequisite_id) VALUES
(2, 1), -- limits requires slope_of_a_line
(3, 2), -- derivatives requires limits
(4, 3), -- chain_rule requires derivatives
(6, 5); -- dynamic_programming requires recursion

-- A demo student
INSERT INTO students (name, email, learning_style) VALUES
('Demo Student', 'demo@student.com', 'CODING');

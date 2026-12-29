# Plain Java unit tests for the SQLite JDBC driver with SQLCipher.
#
# The tests need the driver jar. By default the jar built by
# ../example_linux/do_compile.sh is used. To use another jar run:
#   make JDBC_JAR=/path/to/sqlite-jdbc-sqlcipher-x.y.z.jar
JDBC_JAR ?= $(firstword $(wildcard ../example_linux/sqlite-jdbc-sqlcipher-*.jar))

all: run

check_jar:
	@if [ -z "$(JDBC_JAR)" ] || [ ! -f "$(JDBC_JAR)" ]; then \
		echo ">> ERROR: driver jar not found: '$(JDBC_JAR)'"; \
		echo ">> build it with ../example_linux/do_compile.sh"; \
		echo ">> or run: make JDBC_JAR=/path/to/the.jar"; \
		exit 1; \
	fi
	@echo ">> Using driver jar: $(JDBC_JAR)"

compile_test: check_jar
	@echo ">> Compiling SQLite JDBC Unit Test files..."
	# -encoding UTF-8: some test files contain UTF-8 characters, so the
	# suite must also compile on systems with a non-UTF-8 default encoding.
	javac -encoding UTF-8 -cp "$(JDBC_JAR):." SqliteJdbcUnitTest.java Test*.java

run: compile_test
	@echo ">> Running SQLite JDBC Unit Tests..."
	java -cp ".:$(JDBC_JAR)" SqliteJdbcUnitTest

clean:
	@echo ">> Cleaning up..."
	# Remove all compiled test class files
	rm -f *.class
	# Remove test database files (in case of hard crashes)
	rm -f unit_test_*.db unit_test_*.db-wal unit_test_*.db-shm unit_test_*.db-journal

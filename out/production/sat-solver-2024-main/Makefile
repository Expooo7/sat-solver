.PHONY: run build

build:
	@echo Building...
	javac -d out src/Main.java
# Allow parameters to be passed to the run target
run:
	@echo Running...
	java -cp out src.Main $(INPUT) $(OUTPUT)
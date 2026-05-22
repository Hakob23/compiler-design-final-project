JAVAC    := javac
JAVA     := java
BUILD    := build
EXPECTED := 5

SOURCES := Main.java Scanner.java Parser.java CodeGenerator.java
STAMP   := $(BUILD)/.compiled

.PHONY: all test clean

all: $(STAMP)

$(STAMP): $(SOURCES)
	@mkdir -p $(BUILD)
	$(JAVAC) -d $(BUILD) $(SOURCES)
	@touch $@

test1: test1.src $(STAMP)
	$(JAVA) -cp $(BUILD) Main $<

test: test1
	@./test1 ; got=$$?; \
	if [ $$got -eq $(EXPECTED) ]; then echo "PASS: test1 exit $$got"; \
	else echo "FAIL: test1 exit $$got != $(EXPECTED)"; exit 1; fi

clean:
	rm -rf $(BUILD) test1 test1.s test1.o

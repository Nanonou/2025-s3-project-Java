# === Makefile StickyReminders ===

SRC_DIR = src/fr/iutfbleau/reminder
BUILD_DIR = build
RES_DIR = res
DOC_DIR = doc
LIB_DIR = lib
JAR = stickyreminders.jar
CLASSPATH = $(BUILD_DIR):$(LIB_DIR)/*

# ===============================
# === Fichiers source principaux
# ===============================

MODEL = $(SRC_DIR)/model/Reminder.java \
        $(SRC_DIR)/model/ReminderStore.java \
        $(SRC_DIR)/model/Theme.java

VIEW = $(SRC_DIR)/view/MainWindow.java \
       $(SRC_DIR)/view/ReminderDialog.java \
       $(SRC_DIR)/view/ReminderRenderer.java

CONTROLLER = $(SRC_DIR)/controller/MainController.java \
             $(SRC_DIR)/controller/MouseController.java \
             $(SRC_DIR)/controller/WindowController.java

APP = $(SRC_DIR)/App.java

SOURCES = $(MODEL) $(VIEW) $(CONTROLLER) $(APP)

# ===============================
# === Règles principales
# ===============================

.PHONY: all clean run javadoc build-resources

all: $(JAR) javadoc

$(JAR): $(SOURCES) manifest.mf | build-resources
	@echo "📦 Compilation du projet avec dépendances..."
	@mkdir -p $(BUILD_DIR)
	javac -cp $(CLASSPATH) -d $(BUILD_DIR) $(SOURCES)
	@echo "📁 Copie des ressources..."
	cp -r $(RES_DIR) $(BUILD_DIR)/ 2>/dev/null || true
	@echo "🧩 Création de l archive JAR..."
	jar cfm $(JAR) manifest.mf -C $(BUILD_DIR) .
	@echo "✅ Compilation et création du JAR terminées."


# --- Modèle ---
$(BUILD_DIR)/Reminder.class: $(SRC_DIR)/model/Reminder.java
	javac -cp $(CLASSPATH) -d $(BUILD_DIR) $<

$(BUILD_DIR)/Theme.class: $(SRC_DIR)/model/Theme.java
	javac -cp $(CLASSPATH) -d $(BUILD_DIR) $<

$(BUILD_DIR)/ReminderStore.class: $(SRC_DIR)/model/ReminderStore.java \
	$(SRC_DIR)/model/Reminder.java $(SRC_DIR)/model/Theme.java
	javac -cp $(CLASSPATH) -d $(BUILD_DIR) $<

# --- Vue ---
$(BUILD_DIR)/MainWindow.class: $(SRC_DIR)/view/MainWindow.java \
	$(SRC_DIR)/model/Reminder.java $(SRC_DIR)/model/Theme.java \
	$(SRC_DIR)/model/ReminderStore.java $(SRC_DIR)/view/ReminderRenderer.java
	javac -cp $(CLASSPATH) -d $(BUILD_DIR) $<

$(BUILD_DIR)/ReminderDialog.class: $(SRC_DIR)/view/ReminderDialog.java \
	$(SRC_DIR)/model/Reminder.java $(SRC_DIR)/model/Theme.java
	javac -cp $(CLASSPATH) -d $(BUILD_DIR) $<

$(BUILD_DIR)/ReminderRenderer.class: $(SRC_DIR)/view/ReminderRenderer.java \
	$(SRC_DIR)/model/Reminder.java $(SRC_DIR)/model/Theme.java
	javac -cp $(CLASSPATH) -d $(BUILD_DIR) $<

# --- Contrôleurs ---
$(BUILD_DIR)/MainController.class: $(SRC_DIR)/controller/MainController.java \
	$(SRC_DIR)/view/MainWindow.java $(SRC_DIR)/model/ReminderStore.java
	javac -cp $(CLASSPATH) -d $(BUILD_DIR) $<

$(BUILD_DIR)/MouseController.class: $(SRC_DIR)/controller/MouseController.java \
	$(SRC_DIR)/view/MainWindow.java $(SRC_DIR)/model/Reminder.java
	javac -cp $(CLASSPATH) -d $(BUILD_DIR) $<

$(BUILD_DIR)/WindowController.class: $(SRC_DIR)/controller/WindowController.java \
	$(SRC_DIR)/view/MainWindow.java $(SRC_DIR)/model/ReminderStore.java
	javac -cp $(CLASSPATH) -d $(BUILD_DIR) $<

# --- Application principale ---
$(BUILD_DIR)/App.class: $(SRC_DIR)/App.java \
	$(SRC_DIR)/controller/MainController.java $(SRC_DIR)/model/ReminderStore.java
	javac -cp $(CLASSPATH) -d $(BUILD_DIR) $<

# ===============================
# === Génération Javadoc
# ===============================

javadoc:
	@echo "📝 Génération de la documentation Javadoc..."
	@mkdir -p $(DOC_DIR)
	javadoc -d $(DOC_DIR) -sourcepath src fr.iutfbleau.reminder
	@echo "✅ Documentation générée dans '$(DOC_DIR)'"

# ===============================
# === Copie des ressources
# ===============================

build-resources:
	@mkdir -p $(BUILD_DIR)
	@if [ -d "$(RES_DIR)" ]; then cp -r $(RES_DIR) $(BUILD_DIR)/; fi

# ===============================
# === Exécution et nettoyage
# ===============================

run: $(JAR)
	@echo "🚀 Lancement de StickyReminders..."
	java -cp "$(BUILD_DIR):/export/documents/mariadb-client.jar" fr.iutfbleau.reminder.App

clean:
	@echo "🧹 Nettoyage des fichiers compilés..."
	rm -rf $(BUILD_DIR) $(JAR) $(DOC_DIR)
	@echo "✅ Projet propre."


# --- Récap des commandes --- # 
# make : 		 	compile le code, génère le jar et la javadoc.
# make javadoc : 	génère uniquement la javadoc.
# make run : 	 	exécute le programme .
# make clean : 	 	supprime tous les fichiers générés (doc/, build/, stickyreminders.jar).
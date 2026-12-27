import json
import re
from pathlib import Path

import numpy as np
import tensorflow as tf

DIMENSIONS = 2048
LABELS = ["REMEDY_REFERENCE", "FOLLOW_UP", "SAFETY_CHECK", "SIMILAR_CASES", "CLINICAL_NOTES", "FAVOURITES", "KNOWLEDGE_SEARCH", "GENERAL"]
ROOT = Path(__file__).resolve().parents[1]

PHRASES = {
    "REMEDY_REFERENCE": [
        "Tell me about Sulphur 30",
        "What are the keynotes of Nat Mur",
        "Show remedy reference for Pulsatilla",
        "Complementary and antidote for Lycopodium",
        "What follows well with Calc Fluor",
        "Remedy details for Arnica",
        "Search the materia medica for Belladonna",
        "Give me the keynotes of Bryonia",
        "Tell me about Rhus Tox",
        "Remedy reference for Nux Vomica",
        "What is the duration of action of Sulphur",
        "Show aliases for Nat Phos",
        "சல்ஃபர் பற்றிய தகவல்",
        "நேட்ரம் முர் கீநோட்ஸ்",
        "பல்சட்டில்லா remedy reference",
        "லைகோபொடியம் complementary antidote",
        "அர்னிகா remedy details",
        "பெல் அடோನಾ keynotes",
        "ரஸ் டாக் remedy reference",
        "நக்ஸ் வாமிகா keynotes",
        "கால்சியம் ஃப்ளோர் remedy details",
        "சல்ஃபர் duration of action",
        "மெடோர்ஹினம் nosode reference",
        "கலி சல்ப் biochemic reference"
    ],
    "FOLLOW_UP": [
        "Suggest follow up for this patient",
        "What should I ask at next review",
        "Patient improved but sleep is same",
        "Prepare follow up based on previous visit",
        "Review the latest prescription response",
        "Suggest questions for follow up",
        "Check symptom status at next visit",
        "What changed since last visit",
        "Follow up suggestion for chronic case",
        "Review aggravation and amelioration",
        "Follow up suggestion in Tamil",
        "அடுத்த ஃபாலோ அப் suggestion",
        "Previous visit based follow up",
        "சிம்ப்டம் status follow up",
        "அடுத்த review கேள்விகள்",
        "Last prescription response review",
        "ஃபாலோ அப் for chronic case",
        "ஆக்மென்டேஷன் அமேலியோறேஷன் review",
        "சிம்ப்டம் மாற்றம் follow up",
        "Next visit review suggestion",
        "Patient response follow up",
        "Review sleep appetite follow up",
        "Follow up for new symptoms",
        "Latest visit status review"
    ],
    "SAFETY_CHECK": [
        "Check allergy warning for this prescription",
        "Is this remedy inimical to Nat Mur",
        "Duplicate potency alert",
        "Pregnancy warning for Sulphur 1M",
        "Check duplicate medicine in prescription",
        "Safety check for high potency repeat",
        "Check inimical combination",
        "Allergy warning for this remedy",
        "Check prescription safety alerts",
        "Duplicate remedy warning",
        "அலர்ஜி warning check",
        "இனிமிக்கல் combination check",
        "டুপ்ளிகேட் medicine alert",
        "கர்ப்பகால warning check",
        "High potency repeat safety",
        "Prescription safety check",
        "அலர்ஜி match இருக்கிறதா",
        "இனிமிக்கல் remedy combination",
        "டুপ்ளிகேட் potency warning",
        "Safety alert for this prescription",
        "Allergy and incompatibility check",
        "High potency safety alert",
        "Duplicate remedy safety check",
        "Pregnancy safety warning"
    ],
    "SIMILAR_CASES": [
        "Find previous similar cases with cough",
        "Search past cases by symptoms",
        "Show similar patient cases for headache",
        "Find previous cases with skin rash",
        "Search previous cases for insomnia",
        "Show similar cases with digestive complaint",
        "Find past cases with fever",
        "Search previous cases by chief complaint",
        "Similar cases for joint pain",
        "Find previous cases with anxiety",
        "கடந்த cases search",
        "சிமிலர் cases for headache",
        "Previous cases with cough",
        "பழைய cases symptom search",
        "சிமிலர் patient cases",
        "காசுடன் previous cases",
        "தலைவலி similar cases",
        "தோல் rash previous cases",
        "தூக்கமின்மை similar cases",
        "ஜீர்ண complaint previous cases",
        "காய்ச்சல் previous cases",
        "மூட்டு வலி similar cases",
        "பழைய patient cases search",
        "சிம்ப்டம் based similar cases"
    ],
    "CLINICAL_NOTES": [
        "Show my clinical notes",
        "Search my saved notes",
        "What did I write about Sulphur",
        "Clinical notes for cough",
        "Show doctor notes",
        "My remedy observations",
        "என் clinical notes",
        "saved notes search",
        "டாக்டர் notes",
        "சல்ஃபர் notes",
        "குறிப்புகள் search",
        "my observations"
    ],
    "FAVOURITES": [
        "Show my favourite remedies",
        "My favourites list",
        "Favourite remedies for follow up",
        "Quick access to preferred medicines",
        "Saved favourite remedies",
        "My preferred medicines",
        "என் favourite remedies",
        "favourites list",
        "பிரியமான மருந்துகள்",
        "saved medicines",
        "quick access remedies",
        "my favourites"
    ],
    "KNOWLEDGE_SEARCH": [
        "Search knowledge base for cough",
        "Find in my notes about fever",
        "Search remedy library for headache",
        "Knowledge search for insomnia",
        "Find saved information about Sulphur",
        "Search my clinical knowledge",
        "knowledge base search",
        "notes search for fever",
        "remedy library search",
        "saved information search",
        "knowledge search for cough",
        "my notes search"
    ],
    "GENERAL": [
        "Hello Dr Eahma",
        "What can you do",
        "Help me with clinic",
        "Thank you",
        "Good morning",
        "Who are you",
        "What features are available",
        "Hello",
        "Hi doctor",
        "How can I use this app",
        "வணக்கம் டாக்டர்",
        "என்ன செய்யலாம்",
        "நன்றி",
        "குட் மார்னிங்",
        "Help please",
        "What can I ask",
        "Good evening",
        "Thank you doctor",
        "How does this work",
        "Show help",
        "Namaste",
        "Okay",
        "Hello doctor Eahma",
        "What are your capabilities"
    ]
}


def tokenize(text):
    return re.findall(r"[^\W_]+", text.lower(), flags=re.UNICODE)


def fnv1a(token):
    value = 0x811C9DC5
    for char in token:
        value ^= ord(char)
        value = (value * 0x01000193) & 0xFFFFFFFF
    return value


def vector(text):
    features = np.zeros(DIMENSIONS, dtype=np.float32)
    for token in tokenize(text):
        value = fnv1a(token)
        index = (value >> 1) % DIMENSIONS
        sign = 1.0 if (value & 1) == 0 else -1.0
        features[index] += sign
    norm = np.linalg.norm(features)
    if norm > 0:
        features /= norm
    return features


def main():
    texts = []
    labels = []
    for label_index, label in enumerate(LABELS):
        for phrase in PHRASES[label]:
            texts.append(phrase)
            labels.append(label_index)
    x = np.stack([vector(text) for text in texts]).astype(np.float32)
    y = np.asarray(labels, dtype=np.int32)
    rng = np.random.default_rng(42)
    train_indices = []
    test_indices = []
    for label_index in range(len(LABELS)):
        indices = np.where(y == label_index)[0]
        rng.shuffle(indices)
        test_count = max(1, len(indices) // 5)
        test_indices.extend(indices[:test_count].tolist())
        train_indices.extend(indices[test_count:].tolist())
    rng.shuffle(train_indices)
    rng.shuffle(test_indices)
    x_train, y_train = x[train_indices], y[train_indices]
    x_test, y_test = x[test_indices], y[test_indices]
    model = tf.keras.Sequential([
        tf.keras.layers.Input(shape=(DIMENSIONS,)),
        tf.keras.layers.Dense(64, activation="relu"),
        tf.keras.layers.Dense(len(LABELS), activation="softmax")
    ])
    model.compile(
        optimizer=tf.keras.optimizers.Adam(learning_rate=0.01),
        loss="sparse_categorical_crossentropy",
        metrics=["accuracy"]
    )
    model.fit(x_train, y_train, validation_data=(x_test, y_test), epochs=120, batch_size=8, verbose=0)
    converter = tf.lite.TFLiteConverter.from_keras_model(model)
    converter.optimizations = [tf.lite.Optimize.DEFAULT]
    tflite_model = converter.convert()
    interpreter = tf.lite.Interpreter(model_content=tflite_model)
    interpreter.allocate_tensors()
    input_details = interpreter.get_input_details()[0]
    output_details = interpreter.get_output_details()[0]

    def predict(text):
        input_data = np.expand_dims(vector(text), axis=0).astype(np.float32)
        interpreter.set_tensor(input_details["index"], input_data)
        interpreter.invoke()
        output = interpreter.get_tensor(output_details["index"])[0]
        return int(np.argmax(output))

    predictions = np.asarray([predict(texts[index]) for index in test_indices])
    accuracy = float(np.mean(predictions == y_test))
    output_path = ROOT / "app" / "src" / "main" / "assets" / "dr_eahma_intent.tflite"
    output_path.parent.mkdir(parents=True, exist_ok=True)
    output_path.write_bytes(tflite_model)
    metrics = {
        "labels": LABELS,
        "test_accuracy": accuracy,
        "test_cases": len(test_indices),
        "model_bytes": len(tflite_model),
        "dimensions": DIMENSIONS
    }
    (ROOT / "tools" / "intent_model_metrics.json").write_text(json.dumps(metrics, indent=2) + "\n")
    print(json.dumps(metrics, indent=2))


if __name__ == "__main__":
    main()

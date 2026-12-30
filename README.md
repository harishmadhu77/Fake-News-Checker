Fake News Prediction

A Java machine-learning project that classifies news headlines as real or fake using a Naive Bayes classifier.

This is a learning project. It is not a fact-checking service.

Features
Trains a Naive Bayes classifier on labeled real and fake headlines
Shuffles the data with a fixed random seed for repeatable results
Splits the data into 80% training and 20% testing
Uses Laplace smoothing so unseen words don't break predictions
Reports a confidence value for each prediction
Tech Stack
Java
Naive Bayes classification
Visual Studio Code (or any Java IDE)
Dataset

The project uses a labeled dataset of real and fake news headlines. Search Kaggle for "Fake and Real News Dataset" and download it.

The dataset is not included in this repository. After downloading, place True.csv and Fake.csv in the data/ folder.

Project Structure
fake-news-prediction/
├── data/              # Place True.csv and Fake.csv here
├── src/
│   ├── main/java/     # Application source code
│   └── test/java/     # Unit tests
├── README.md
└── .gitignore
How It Works
The program loads real and fake headlines from the data/ folder.
It shuffles the data with a fixed random seed and splits it: 80% for training, 20% for testing.
The Naive Bayes classifier learns how often each word appears in fake and real headlines.
For a new headline, the model scores it as fake and as real, picks the higher score, and shows a confidence value.
Getting Started
Prerequisites
Java [version you used]
Visual Studio Code or another Java IDE
Steps
Clone the repository:
bash
git clone [repository URL]
Download the dataset and place True.csv and Fake.csv in the data/ folder.
Open the project folder in VS Code.
Run the main class: [MainClassName].
Running Tests

Run the test classes in src/test/java from your IDE, or use [your test command].

Limitations
Headlines alone often lack enough context to judge accuracy.
The model can learn bias from its training data.
Confidence is a probability estimate from the model's scores. It does not prove that a headline is true or false.

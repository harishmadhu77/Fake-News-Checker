# Fake News Prediction

## Project Overview

Fake News Prediction is a Java machine-learning project that classifies news headlines as real or fake. It uses a Naive Bayes classifier trained on a labeled dataset and shows a confidence value for each prediction. Our team of four built it as a learning project. It is not a fact-checking service.

## Project Objectives

- Classify news headlines as real or fake
- Apply Naive Bayes to text data
- Split the data into training and testing sets to measure learning
- Show a confidence value for each prediction
- Understand the limits of machine learning for fact-checking

## Dataset Information

- **Source:** Kaggle, "Fake and Real News Dataset"
- **Files:** `True.csv` (real news) and `Fake.csv` (fake news)
- **Labels:** Each headline is labeled real or fake
- **Split:** 80% for training and 20% for testing, after shuffling with a fixed random seed
- **Note:** The dataset is not included in this repository. Download it and place both files in the `data/` folder.

## Technologies Used

- Java
- Naive Bayes classification
- H2 database
- Visual Studio Code

## Project Workflow

1. Load the real and fake headlines from the `data/` folder.
2. Shuffle the data and split it into training and testing sets.
3. Train the Naive Bayes model on word patterns in the training set.
4. Evaluate the model on the testing set.
5. Predict whether a new headline is real or fake, and show a confidence value.
6. Save prediction history and show results on the dashboard.

## Dashboard

After the app starts, open the dashboard at `http://localhost:8080`. It shows an overview of the model, the data split, how confidence is calculated, and the project's limitations.

## Project Structure

```
fake-news-prediction/
├── data/           # True.csv and Fake.csv (not uploaded to GitHub)
├── src/
│   ├── main/java/  # Application source code
│   └── test/java/  # Unit tests
├── README.md
└── .gitignore
```

## Requirements

- Java JDK 
- Visual Studio Code with the Java extension, or another Java IDE
- Git and a GitHub account, for uploading the project
- The Kaggle dataset files: `True.csv` and `Fake.csv`

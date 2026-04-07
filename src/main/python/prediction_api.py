from flask import Flask, request, jsonify
from prediction_model import predict, train_and_save
import os

app = Flask(__name__)

if not os.path.exists('rf_model.pkl'):
    print("First run — training Random Forest...")
    train_and_save()

@app.route('/predict', methods=['POST'])
def predict_endpoint():
    try:
        data = request.get_json()
        result = predict(data)
        return jsonify(result)
    except Exception as e:
        return jsonify({'error': str(e), 'score': 50.0, 'grade': 'C'}), 500

@app.route('/health', methods=['GET'])
def health():
    return jsonify({
        'status': 'ok',
        'model': 'Random Forest',
        'paper_accuracy': '82%',
        'paper_recall': '0.92',
        'paper_auc': '0.79'
    })

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=False)
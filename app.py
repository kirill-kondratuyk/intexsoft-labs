from flask import Flask, jsonify

app = Flask(__name__)


@app.route('/api/books/search', methods=['GET'])
def search_books():
    return jsonify({"books": []})


if __name__ == '__main__':
    app.run(debug=True)

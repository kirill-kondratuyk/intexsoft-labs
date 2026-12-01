from flask import Flask, jsonify, request

app = Flask(__name__)

BOOKS = [
    {"title": "Мастер и Маргарита", "author": "Михаил Булгаков", "year": 1967},
    {"title": "Преступление и наказание", "author": "Федор Достоевский", "year": 1866},
    {"title": "Война и мир", "author": "Лев Толстой", "year": 1869},
    {"title": "Тихий Дон", "author": "Михаил Шолохов", "year": 1940},
]


@app.route('/api/books/search', methods=['GET'])
def search_books():
    title = request.args.get('title', '')
    books = [b for b in BOOKS if title.lower() in b["title"].lower()]
    return jsonify({"books": books})


if __name__ == '__main__':
    app.run(debug=True)

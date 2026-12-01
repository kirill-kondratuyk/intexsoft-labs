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
    author = request.args.get('author', '')
    year_from = int(request.args.get('yearFrom', 0))
    books = [b for b in BOOKS if author.lower() in b["author"].lower() and b["year"] >= year_from]
    return jsonify({"books": books})


if __name__ == '__main__':
    app.run(debug=True)

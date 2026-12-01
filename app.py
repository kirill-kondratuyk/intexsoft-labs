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
    # Получаем все возможные параметры из запроса
    title = request.args.get('title', '')
    author = request.args.get('author', '')
    year_from_str = request.args.get('yearFrom', '0')
    
    try:
        year_from = int(year_from_str)
    except ValueError:
        year_from = 0

    books = BOOKS

    if author:
        books = [b for b in books if author.lower() in b["author"].lower()]
    
    if year_from > 0:
        books = [b for b in books if b["year"] >= year_from]
        
    if title:
        books = [b for b in books if title.lower() in b["title"].lower()]

    return jsonify({"books": books})


if __name__ == '__main__':
    app.run(debug=True)
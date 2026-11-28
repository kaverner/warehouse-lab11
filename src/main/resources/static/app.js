const form = document.querySelector('#product-form');
const catalog = document.querySelector('#catalog');
const status = document.querySelector('#status');
const currency = new Intl.NumberFormat('uk-UA', {style: 'currency', currency: 'UAH'});

function element(tag, text) {
    const item = document.createElement(tag);
    item.textContent = text;
    return item;
}

async function refresh() {
    const response = await fetch('/api/products');
    if (!response.ok) throw new Error(`Помилка завантаження (${response.status})`);
    const products = await response.json();
    catalog.replaceChildren(...products.map(product => {
        const card = document.createElement('article');
        const image = document.createElement('img');
        image.src = product.image;
        image.alt = product.name;
        card.append(image, element('h3', product.name), element('p', product.sku),
            element('strong', currency.format(product.price)));
        return card;
    }));
}

form.addEventListener('submit', async event => {
    event.preventDefault();
    const button = form.querySelector('button');
    button.disabled = true;
    try {
        const values = new FormData(form);
        const response = await fetch('/api/products', {
            method: 'POST', headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({sku: values.get('sku'), name: values.get('name'),
                price: values.get('price')})
        });
        if (!response.ok) throw new Error(response.status === 409
            ? 'Такий артикул уже існує.' : `Помилка збереження (${response.status})`);
        form.reset();
        await refresh();
        status.textContent = 'Товар збережено.';
    } catch (error) {
        status.textContent = error.message;
    } finally {
        button.disabled = false;
    }
});

refresh().catch(error => { status.textContent = error.message; });

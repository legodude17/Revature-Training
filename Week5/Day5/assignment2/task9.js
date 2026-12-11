async function getPostAsync(id) {
    const resultEl = document.getElementById("result");
    resultEl.textContent = "Loading...";
    try {
        const res = await fetch("https://jsonplaceholder.typicode.com/posts/" + id);
        if (!res.ok) {
            throw new Error("Post not found (404)"); // Fetch does not reject on a 404 response because it is not a failure of the network request
        }
        const data = await res.json();
        resultEl.innerHTML = `<h2>${data.title}</h2><p>${data.body}</p>`;
    } catch (err) {
        resultEl.textContent = err.message;
    } finally {
        if (resultEl.textContent === "Loading...") {
            resultEl.textContent = "";
        }
    }
}

async function getAllPosts() {
    for (const id of [1, 2, 3]) {
        const res = await fetch("https://jsonplaceholder.typicode.com/posts/" + id);
        const data = await res.json();
        console.log(data.title);
    }
}
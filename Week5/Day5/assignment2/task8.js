document.querySelector("form").addEventListener("submit", ev => {
    ev.preventDefault();
    const title = document.getElementById("title").value;
    const body = document.getElementById("body").value;
    fetch("https://jsonplaceholder.typicode.com/posts", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({title, body, id: 1})
    })
        .then(res => {
            console.log(res.status); // Status indicates what the server did with this request, a success (200), client error (400), or server error(500)
            return res.json();
        })
        .then(data => {
            console.log(data.id);
            console.log(data);
        });
})
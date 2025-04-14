function createElement(type, ...children) {
    const element = document.createElement(type);

    children.forEach(child => {
        if (typeof child === 'string') {
            // Create a text node for string children
            element.appendChild(document.createTextNode(child));
        } else if (child instanceof Node) {
            // Append DOM nodes directly (includes HTMLElement)
            element.appendChild(child);
        } else if (child != null) {
            // Convert other non-null values to strings
            element.appendChild(document.createTextNode(String(child)));
        }
    });

    return element;
}

function ul(...children) {
    return createElement("ul", ...children);
}

export { createElement };
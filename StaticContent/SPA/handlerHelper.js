export function createElement(type, ...children) {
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

export function ul(...children) {
    return createElement("ul", ...children);
}

export function li(...children) {
    return createElement("li", ...children);
}

export function a(...children) {
    return createElement("a", ...children);
}

export function div(...children) {
    return createElement("div", ...children);
}

export function h1(...children) {
    return createElement("h1", ...children);
}


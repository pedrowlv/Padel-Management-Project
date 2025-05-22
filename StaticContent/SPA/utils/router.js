const routes = [];

let notFoundRouteHandler = () => { throw "Route handler for unknown routes not defined"; };

function addRouteHandler(pathTemplate, handler) {
    const paramNames = [];
    const regexPath = pathTemplate.replace(/{([^}]+)}/g, (_, paramName) => {
        paramNames.push(paramName);
        return "([^/]+)";
    });
    const regex = new RegExp(`^${regexPath}$`);
    routes.push({ regex, handler, paramNames });
}

function addDefaultNotFoundRouteHandler(notFoundRH) {
    notFoundRouteHandler = notFoundRH;
}

function getRouteHandler(path) {
    for (const route of routes) {
        const match = path.match(route.regex);
        if (match) {
            const params = {};
            route.paramNames.forEach((name, index) => {
                params[name] = match[index + 1];
            });
            console.log("Matched route:", route);
            console.log("Handler:", route.handler);
            return (mainContent) => route.handler(mainContent, params);
        }
    }
    return notFoundRouteHandler;
}

const router = {
    addRouteHandler,
    getRouteHandler,
    addDefaultNotFoundRouteHandler
};

export default router;
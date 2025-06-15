const routes = [];

let notFoundRouteHandler = () => { throw "Route handler for unknown routes not defined"; };

function addRouteHandler(pathTemplate, handler) {
    const paramNames = [];
    const templateSegments = pathTemplate.split("/");
    const routePathParts = [];

    for (const segment of templateSegments) {
        if (segment.startsWith("{") && segment.endsWith("}")) {
            const paramName = segment.substring(1, segment.length - 1);
            paramNames.push(paramName);
            routePathParts.push(null);
        } else {
            routePathParts.push(segment);
        }
    }
    routes.push({ pathParts: routePathParts, handler, paramNames });
}

function addDefaultNotFoundRouteHandler(notFoundRH) {
    notFoundRouteHandler = notFoundRH;
}

function getRouteHandler(path, queryParams) {
    const currentPathParts = path.split("/");

    for (const route of routes) {
        if (route.pathParts.length !== currentPathParts.length) {
            continue;
        }

        const extractedParams = {};
        let paramIndex = 0;
        let match = true;

        for (let i = 0; i < route.pathParts.length; i++) {
            if (route.pathParts[i] === null) {
                if (paramIndex < route.paramNames.length) {
                    extractedParams[route.paramNames[paramIndex]] = decodeURIComponent(currentPathParts[i]);
                    paramIndex++;
                } else {
                    match = false;
                    break;
                }
            } else if (route.pathParts[i] !== currentPathParts[i]) {
                match = false;
                break;
            }
        }

        if (match && paramIndex === route.paramNames.length) {
            const wrapper = (mainContent) => route.handler(mainContent, extractedParams, queryParams);
            wrapper.originalHandler = route.handler;
            return wrapper;
        }
    }

    return notFoundRouteHandler
}

const router = {
    addRouteHandler,
    getRouteHandler,
    addDefaultNotFoundRouteHandler
};

export default router;
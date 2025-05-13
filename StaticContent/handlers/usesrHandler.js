import {userViews} from "../views/userViews.js";
import {usersData} from "../data/usersData.js";
import {errorViews} from "../views/errorViews.js";

async function getUser(mainContent, params){
    try{
        const user = await usersData.fetchUserById(params.uid);
        userViews.viewUser(user, mainContent);
    } catch(error){
        console.error("Error fetching user:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

export const userHandler = {
    getUser
}
<script setup lang="ts">
import {Alert, Button} from "agnostic-vue";
import {FontAwesomeIcon} from "@fortawesome/vue-fontawesome";
import config from "@/config";
import {showToast, Toast} from "@/ts/toasts";
import {faCheck, faXmark} from "@fortawesome/free-solid-svg-icons";
import {onMounted, type Ref, ref} from "vue";
import {useRouter} from 'vue-router';
import type Assignee from "@/model/AssigneeInterface"


/** Reference list of all assignees. */
const assigneeList: Ref<Assignee[]> = ref([]);

/** Vue Router instance for navigation. */
const navigationRouter = useRouter();



/**
 * Gets all assignees from the server
 * Displays an error toast in case of failure
 */
function getAssignees() {
    fetch(`${config.apiBaseUrl}/assignees`, { method: "GET", headers: { "Content-Type": "application/json" } })
        .then(serverResponse => {
            if (!serverResponse.ok) {
                throw new Error(`Failed to fetch assignees. Server responded with status: ${serverResponse.status}`);
            }
            return serverResponse.json();
        })
        .then(jsonData => {
            assigneeList.value = jsonData as Assignee[];
            console.log('Fetched Assignees:', assigneeList.value);
        })
        .catch(error => {
            console.error("Error fetching assignees:", error.message);
            showToast(new Toast("Error", `Could not fetch assignees: ${error.message}`, "error", faXmark, 10));
        });
}



/**
 * Navigates to Create Assignee View
 */
function navigateToNewAssignee() {
    navigationRouter.push({path: '/create-assignee'});
}

/**
 * Calls the `getAssignees` function to fetch all assignees from the server
 * and populate the list of assignees in the component.
 */
onMounted(() => getAssignees());


</script>

<template>
    <div>
        <header>
            <h1 class="pageTitle">Manage Assignees</h1>
            <Button @click="navigateToNewAssignee" mode="primary" class="createNewAssigneeButton">
                <FontAwesomeIcon icon="plus" /> New Assignee
            </Button>
        </header>

        <section>
            <Alert v-if="assigneeList.length === 0" type="warning" class="emptyAlert">
                No assignees found. Add a new assignee to get started.
            </Alert>

            <div v-else class="assigneeGrid">
                <article class="assigneeCard" v-for="assignee in assigneeList" :key="assignee.id">
                    <header>
                        <h2 class="assigneeName">{{ assignee.prename }} {{ assignee.name }}</h2>
                    </header>
                    <p class="assigneeEmail">Email: {{ assignee.email }}</p>
                    <footer>
                        <Button
                            mode="secondary"
                            class="editAssigneeButton"
                            @click="navigationRouter.push(`/assignees/${assignee.id}`)">
                            <FontAwesomeIcon icon="pen-to-square" /> Edit
                        </Button>
                    </footer>
                </article>
            </div>
        </section>
    </div>
</template>


<style scoped>

h1 {
    text-align: center;
    font-size: 28px;
    color: #2e7d32;
    margin-bottom: 20px;
}

.assigneeSection h3 {
    font-size: 20px;
    color: #1b5e20;
    margin-bottom: 10px;
}

.assigneeSection p {
    font-size: 16px;
    color: #333;
    margin-bottom: 10px;
}

body {
    font-family: Arial, sans-serif;
    background-color: #f4f7f6;
    margin: 0;
    padding: 0;
}

.pageTitle {
    text-align: center;
    font-size: 28px;
    color: #2e7d32;
    margin-bottom: 20px;
}

.createNewAssigneeButton {
    display: block;
    margin: 20px auto;
    background-color: #4caf50;
    color: white;
    padding: 10px 15px;
    border: none;
    border-radius: 5px;
    font-size: 16px;
    cursor: pointer;
    transition: background-color 0.3s ease;
}


.createNewAssigneeButton:hover {
    background-color: #388e3c;
}

.assigneeGrid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: 20px;
    padding: 20px;
}

.assigneeCard {
    background-color: #f1f8e9;
    border: 2px solid #4caf50;
    border-radius: 8px;
    padding: 15px;
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
    transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.assigneeCard:hover {
    transform: translateY(-5px);
    box-shadow: 0 6px 12px rgba(0, 0, 0, 0.15);
}

.assigneeName {
    font-size: 20px;
    color: #1b5e20;
    margin-bottom: 8px;
}

.assigneeEmail {
    font-size: 16px;
    color: #333;
    margin-bottom: 15px;
}


.editAssigneeButton {
    background-color: #388e3c;
    color: white;
    padding: 8px 12px;
    border-radius: 5px;
    font-size: 14px;
    cursor: pointer;
    transition: background-color 0.3s ease;
}

.editAssigneeButton:hover {
    background-color: #fb8c00;
}
</style>


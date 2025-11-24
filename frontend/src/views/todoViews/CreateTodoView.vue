<script setup lang="ts">
import {Button, ButtonGroup, Input} from "agnostic-vue";
import config from "@/config";
import {showToast, Toast} from "@/ts/toasts";
import {faCheck, faXmark} from "@fortawesome/free-solid-svg-icons";
import {useRouter} from 'vue-router';
import {FontAwesomeIcon} from "@fortawesome/vue-fontawesome";
import type {Ref} from "vue";
import {onMounted, ref, watch} from "vue";
import type Todo from "@/model/TodoInterface"
import type Assignee from "@/model/AssigneeInterface";

/**
 * Vue Router instance for navigation
 */
const navigationRouter = useRouter();

/**
 * Reference to track validity of the Todo title
 */
const todoTitleValidation = ref(true);

/**
 * Reference to track validity of the Todo description
 */
const todoDescriptionValidation = ref(true);

/**
 * Reference to track validity of the Todo dueDate
 */
const todoDueDateValidation = ref(true);

/**
 * List of available assignees
 * @type {Ref<Assignee[]>}
 */
const availableAssignees: Ref<Assignee[]> = ref([]);

/**
 * Data for the new Todo
 * @type {Ref<Todo>}
 */
const todoData = ref<Todo>({
    id: 0,
    title: '',
    description: '',
    category: '',
    finished: false,
    createdDate: new Date(),
    dueDate: new Date(),
    finishedDate: new Date(),
    assigneeList: [],
});


/**
 * Sends a new Todo to the API for saving
 */
function postTodo() {
    const requestPayload = {
        title: todoData.value.title,
        description: todoData.value.description,
        createdDate: todoData.value.createdDate.getTime(),
        dueDate: todoData.value.dueDate.getTime(),
        assigneeList: todoData.value.assigneeList,
    };

    fetch(`${config.apiBaseUrl}/todos`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify(requestPayload),
    })
        .then((serverResponse) => {
            if (!serverResponse.ok) {
                throw new Error(`Failed to create todo. Status: ${serverResponse.status}`);
            }
            return serverResponse.json();
        })
        .then((jsonData) => {
            showToast(new Toast("Success", `Todo created successfully with ID: ${jsonData.id}.`, "success", faCheck, 5));
            redirectToTodos();
        })
        .catch((error) => {
            const errorMessage = error instanceof Error ? error.message : "An unknown error occurred.";
            showToast(new Toast("Error", errorMessage, "error", faXmark, 10));
        });
}


/**
 * Redirects the user back to the Todo overview page
 */
function redirectToTodos() {
    const destination = '/';
    navigationRouter.push(destination);
}

/**
 * Fetches the list of available assignees from the API
 */
function getAssignees() {
    fetch(`${config.apiBaseUrl}/assignees`, { method: "GET", headers: { "Access-Control-Allow-Origin": "*" } })
        .then(serverResponse => serverResponse.json())
        .then(assigneeData => assigneeData as Assignee[])
        .then(assigneeList => {
            availableAssignees.value = assigneeList;
        })
        .catch(fetchError => showToast(new Toast("Error", fetchError, "error", faXmark, 10)));
}


/**
 * Converts a Date object into a custom-formatted string
 * @param {Date} inputDate date to format
 * @returns {string} formatted date string
 */
const convertDateToCustomString = (inputDate: Date): string => {
    const y = inputDate.getFullYear();
    const m = String(inputDate.getMonth() + 1).padStart(2, '0');
    const d = String(inputDate.getDate()).padStart(2, '0');
    const h = String(inputDate.getHours()).padStart(2, '0');
    const min = String(inputDate.getMinutes()).padStart(2, '0');
    return `${d}-${m}-${y}T${h}:${min}`;
};

/**
 * Converts a date string into a Date object
 * @param {string} inputDateString date string to convert
 * @returns {Date} created Date object
 */
const convertInputToDate = (inputDateString: string): Date => {
    return new Date(inputDateString);
};

// reference for the due date input
const dueDateInput = ref(convertDateToCustomString(todoData.value.dueDate));

/**
 * Watches for changes in the `dueDateInput` value
 *
 * @param {string} updatedValue new value of the `dueDateInput` after the change
 */
watch(dueDateInput, (updatedValue) => {
    const convertedDate = convertInputToDate(updatedValue);
    if (!isNaN(convertedDate.getTime())) {
        todoData.value.dueDate = convertedDate;
    } else {
        console.warn("Ungültiges Datum eingegeben:", updatedValue);
        showToast(new Toast("Error", "Ungültiges Datum. Bitte ein gültiges Datum eingeben.", "error", faXmark, 5));
    }
});


/**
 * Validates the Todo inputs
 * @returns {boolean} Returns true if all inputs are valid
 */
function validateTodoInputs(): boolean {
    const hasValidTitle = todoData.value.title.trim().length > 0;
    const hasValidDescription = todoData.value.description.trim().length > 0;
    const hasValidDueDate = !Number.isNaN(todoData.value.dueDate.getTime());

    todoTitleValidation.value = hasValidTitle;
    todoDescriptionValidation.value = hasValidDescription;
    todoDueDateValidation.value = hasValidDueDate;

    return hasValidTitle && hasValidDescription && hasValidDueDate;
}


/**
 * Adds an assignee to the Todo if they are not already assigned
 * @param {Assignee} assignee assignee to add
 */
function assignToTodo(assignee: Assignee) {
    const alreadyAssigned = todoData.value.assigneeList.some(existingAssignee => existingAssignee.id === assignee.id);

    if (!alreadyAssigned) {
        todoData.value.assigneeList.push(assignee);
        showToast(new Toast("Success", "Assignee was successfully assigned.", "success", faCheck, 3));
    } else {
        showToast(new Toast("Error", "This assignee is already assigned to this task.", "error", faXmark, 3));
    }
}


/**
 * Validates the inputs and submits the Todo if valid
 */
function handleSubmit() {
    if (!validateTodoInputs()) {
        showToast(new Toast("Error", "All required fields must be completed.", "error", faXmark, 5));
        return;
    }
    postTodo();
}


/**
 * Removes an assignee from the Todo
 * @param {number} assigneeId id of the assignee to remove
 */
function deleteAssigneeFromTodo(assigneeId: number) {
    const assigneeIndex = todoData.value.assigneeList.findIndex(assignee => assignee.id === assigneeId);

    if (assigneeIndex !== -1) {
        todoData.value.assigneeList = [
            ...todoData.value.assigneeList.slice(0, assigneeIndex),
            ...todoData.value.assigneeList.slice(assigneeIndex + 1),
        ];
        showToast(new Toast("Success", "The assignee was successfully removed from the task.", "success", faCheck, 3));
    } else {
        showToast(new Toast("Error", "Invalid assignee selection. Please try again.", "error", faXmark, 3));
    }
}


//Runs initial data fetching when the component is mounted.
onMounted(() => getAssignees());
</script>

<template>
    <div class="taskForm">
        <h1 class="formHeader">Add a New Task</h1>
        <form @submit.prevent="postTodo" class="taskFormContent">
            <div class="formField">
                <Input
                    id="title"
                    v-model="todoData.title"
                    label="Title"
                    placeholder="Enter a title for your Todo"
                    type="text"
                    :is-invalid="!todoTitleValidation"
                    class="inputStyled"
                />
            </div>

            <div class="formField">
                <Input
                    id="description"
                    v-model="todoData.description"
                    label="Description"
                    placeholder="Describe your Todo"
                    type="text"
                    :is-invalid="!todoDescriptionValidation"
                    class="inputStyled"
                />
            </div>

            <div class="formField">
                <Input
                    id="dueDate"
                    v-model="convertDateToCustomString"
                    label="DueDate"
                    type="datetime-local"
                    placeholder="Select a DueDate"
                    :is-invalid="!todoDueDateValidation"
                    class="inputStyled"
                />
            </div>

            <div class="assigneesContainer">
                <div class="availableTeam green-box">
                    <h2>Select Assignees</h2>
                    <div
                        v-for="assignee in availableAssignees"
                        :key="assignee.id"
                        class="teamMember"
                    >
                        <span>{{ assignee.prename }} {{ assignee.name }}</span>
                        <Button
                            @click="assignToTodo(assignee)"
                            mode="primary"
                            class="actionButton"
                        >
                            Add
                        </Button>
                    </div>
                </div>

                <div class="selectedTeam green-box">
                    <h2>Assigned Members</h2>
                    <div
                        v-for="assignee in todoData.assigneeList"
                        :key="assignee.id"
                        class="teamMember"
                    >
                        <span>{{ assignee.prename }} {{ assignee.name }}</span>
                        <Button
                            @click="deleteAssigneeFromTodo(assignee.id)"
                            mode="secondary"
                            class="actionButton"
                        >
                            Remove
                        </Button>
                    </div>
                </div>
            </div>

            <div class="formActions">
                <Button
                    class="saveButton"
                    @click="handleSubmit"
                    mode="primary"
                >
                    <FontAwesomeIcon icon="check" class="iconSpacing" />
                    Save Task
                </Button>
                <Button
                    class="cancelButton"
                    @click="redirectToTodos"
                    mode="secondary"
                >
                    <FontAwesomeIcon icon="xmark" class="iconSpacing" />
                    Cancel
                </Button>
            </div>
        </form>
    </div>
</template>

<style scoped>
.taskForm {
    background-color: #2b2b2b;
    border-radius: 10px;
    max-width: 800px;
    margin: 0 auto;
    padding: 20px;
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.formHeader {
    text-align: center;
    color: #2e7d32;
    font-size: 24px;
    margin-bottom: 20px;
    font-weight: bold;
}

.formField {
    margin-bottom: 20px;
}

.formField label {
    color: #fff;
    font-size: 14px;
    font-weight: bold;
}

.inputStyled input {
    background-color: #fff;
    border: 1px solid #ccc;
    border-radius: 5px;
    padding: 10px;
    font-size: 16px;
    width: 100%;
    color: #000;
}

.inputStyled input:focus {
    border-color: #4caf50;
    outline: none;
}

.assigneesContainer {
    display: flex;
    justify-content: space-between;
    margin: 20px 0;
}

.availableTeam,
.selectedTeam {
    background-color: #4caf50;
    padding: 15px;
    border-radius: 5px;
    box-shadow: 0 3px 6px rgba(0, 0, 0, 0.1);
    flex: 1;
    margin: 0 10px;
}

.teamMember {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;
    padding: 8px;
    background-color: #fff;
    border-radius: 5px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.teamMember span {
    font-size: 16px;
    color: #333;
}

.formActions {
    display: flex;
    justify-content: space-between;
    margin-top: 20px;
}

.saveButton {
    background-color: #4caf50;
    color: white;
    padding: 10px 15px;
    border-radius: 5px;
    transition: background-color 0.3s;
}

.saveButton:hover {
    background-color: #388e3c;
}

.cancelButton {
    background-color: #e53935;
    color: white;
    padding: 10px 15px;
    border-radius: 5px;
    transition: background-color 0.3s;
}

.cancelButton:hover {
    background-color: #c62828;
}

.iconSpacing {
    margin-right: 5px;
}
</style>

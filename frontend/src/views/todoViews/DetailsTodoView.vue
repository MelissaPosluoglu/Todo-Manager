<script setup lang="ts">
import {Button, ButtonGroup, ChoiceInput, Input, Spinner} from "agnostic-vue";
import config from "@/config";
import {showToast, Toast} from "@/ts/toasts";
import {faCheck, faXmark} from "@fortawesome/free-solid-svg-icons";
import {useRoute, useRouter} from 'vue-router';
import type {Ref} from "vue";
import {computed, onMounted, ref} from "vue";
import {FontAwesomeIcon} from "@fortawesome/vue-fontawesome";
import type Todo from "@/model/TodoInterface";
import type Assignee from "@/model/AssigneeInterface";

// Enum representing the various states of the page.
enum PageState {
    LOADING,
    SUCCESS,
    ERROR
}

/**
 * A reference to track the current state of the page
 * Initially set to `LOADING`
 * @type {Ref<PageState>}
 */
const currentPageState = ref(PageState.LOADING);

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
 * Computed property that extracts the current Todo id from the route parameters
 * @returns {string} current Todo id
 */
const currentTodoId = computed(() => {
    const identifier = currentRouteParams.id;
    return Array.isArray(identifier) ? identifier[0] : identifier;
});

/**
 * Vue Router instance for navigation
 */
const navigationRouter = useRouter();

/**
 * A reference to store the list of available assignees
 */
const availableAssignees: Ref<Assignee[]> = ref([]);

/**
 * A reference to store the current Todo that is being updated
 */
const todoToUpdate: Ref<Todo | undefined> = ref(undefined);

/**
 * Vue Route instance to access route parameters
 */
const currentRoute = useRoute();

/**
 * Object containing route parameters, such as the Todo id
 */
const currentRouteParams = currentRoute.params;


/**
 * Fetches the details of Todo by its id and
 * updates the `todoToUpdate` reference
 *
 * @param id id of the Todo to fetch
 */
function getTodo(id: string) {
    fetch(`${config.apiBaseUrl}/todos/${currentTodoId.value}`, { method: "GET" })
        .then(serverResponse => {
            if (!serverResponse.ok) {
                throw new Error(`Failed to fetch todo with id: ${currentTodoId.value}`);
            }
            return serverResponse.json();
        })
        .then(todoDetails => {
            const todoData = todoDetails as Todo;
            todoToUpdate.value = {
                ...todoData,
                createdDate: new Date(todoData.createdDate),
                dueDate: new Date(todoData.dueDate),
                finishedDate: todoData.finishedDate ? new Date(todoData.finishedDate) : null
            };
            todoToUpdate.value.finished = todoData.finished;
            currentPageState.value = PageState.SUCCESS;
        })
        .catch(error => {
            showToast(new Toast("Error", `Unable to load todo: ${error.message}`, "error", faXmark, 10));
            currentPageState.value = PageState.ERROR;
        });
}


/**
 * Deletes the current Todo and navigates back to the Todo list
 */
function deleteTodo() {
    fetch(`${config.apiBaseUrl}/todos/${currentTodoId.value}`, {
        method: "DELETE"
    })
        .then(serverResponse => {
            if (serverResponse.ok) {
                showToast(new Toast("Success", `Todo with id ${currentTodoId.value} has been removed successfully!`, "success", faCheck, 5));
                redirectToTodos();
            } else {
                throw new Error(`Failed to delete Todo. Status code: ${serverResponse.status}`);
            }
        })
        .catch(error => {
            const errorMessage = error instanceof Error ? error.message : "An unexpected error occurred.";
            showToast(new Toast("Error", errorMessage, "error", faXmark, 10));
        });
}


/**
 * Updates the current Todo with the latest details entered by the user
 */
function putTodo() {
    const url = `${config.apiBaseUrl}/todos/${currentTodoId.value}`;
    const payload = {
        id: todoToUpdate.value?.id,
        title: todoToUpdate.value?.title,
        description: todoToUpdate.value?.description,
        category: todoToUpdate.value?.category,
        finished: todoToUpdate.value?.finished,
        createdDate: todoToUpdate.value?.createdDate.getTime(),
        dueDate: todoToUpdate.value?.dueDate.getTime(),
        finishedDate: todoToUpdate.value?.finished ? todoToUpdate.value.finishedDate?.getTime() : null,
        assigneeIdList: todoToUpdate.value?.assigneeList.map(assignee => assignee.id), // Nur die IDs der Assignees
    };


    fetch(url, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify(payload),
    })
        .then((serverResponse) => {
            if (!serverResponse.ok) {
                throw new Error(`Failed to update Todo. Status: ${serverResponse.status}`);
            }
            return serverResponse.json();
        })
        .then((updatedTodo) => {
            getTodo(currentTodoId.value);
            showToast(
                new Toast(
                    "Success",
                    `Todo with id ${updatedTodo.id} was successfully updated.`,
                    "success",
                    faCheck,
                    5
                )
            );
            redirectToTodos();
        })
        .catch((error) => {
            const errorMessage = error instanceof Error ? error.message : "An unexpected error occurred.";
            showToast(new Toast("Error", errorMessage, "error", faXmark, 10));
        });
}

/**
 *  Fetches the list of available assignees from the backend.
 */
function getAssignees() {
    fetch(`${config.apiBaseUrl}/assignees`, {method: "GET", headers: {"Access-Control-Allow-Origin": "*"}})
        .then(serverResponse => serverResponse.json())
        .then(jsonData => jsonData as Assignee[])
        .then(data => {
            availableAssignees.value = data;
        })
        .catch(error => showToast(new Toast("Error", error, "error", faXmark, 10)));
}

/**
 * Redirects the user to the Todo list page.
 */
function redirectToTodos() {
    const destination = '/';
    navigationRouter.push(destination);
}


/**
 * Toggles the finished status of the current Todo
 */
function toggleFinishedStatus() {
    if (!todoToUpdate.value) {
        return;
    }
    todoToUpdate.value.finished = !todoToUpdate.value.finished;
    updateFinishedDate();
}


/**
 * Converts a Date object to a formatted string in the format `YYYY-MM-DDTHH:mm`
 *
 * @param {Date} date date to be formatted
 * @returns {string} formatted date string
 */
function convertToFormattedDateTime(date: Date): string {
    const components = {
        year: date.getFullYear(),
        month: String(date.getMonth() + 1).padStart(2, '0'),
        day: String(date.getDate()).padStart(2, '0'),
        hour: String(date.getHours()).padStart(2, '0'),
        minute: String(date.getMinutes()).padStart(2, '0'),
    };

    return `${components.year}-${components.month}-${components.day}T${components.hour}:${components.minute}`;
}


/**
 * Deletes an assignee from the current Todo's assignee list
 *
 * @param assigneeId id of the assignee to be removed
 */
function deleteAssigneeFromTodo(assigneeId: number) {
    if (!todoToUpdate.value) {
        return;
    }

    const assigneeIndex = todoToUpdate.value.assigneeList.findIndex(assignee => assignee.id === assigneeId);

    if (assigneeIndex !== -1) {
        todoToUpdate.value.assigneeList = todoToUpdate.value.assigneeList.filter((_, idx) => idx !== assigneeIndex);
        showToast(new Toast("Success", "The selected assignee has been removed successfully.", "success", faCheck, 3));
    } else {
        showToast(new Toast("Error", "Invalid assignee selection. No changes were made.", "error", faXmark, 3));
    }
}

/**
 * Updates the finished date of the current Todo
 */
function updateFinishedDate() {
    if (!todoToUpdate.value) {
        return;
    }

    todoToUpdate.value.finishedDate = todoToUpdate.value.finished ? new Date() : null;
}

/**
 * Modifies the due date of the current Todo based on user input
 *
 * @param {Event} event  event triggered by the input field change.
 */
function modifyDueDate(event: Event) {
    const target = event.target as HTMLInputElement;
    if (!todoToUpdate.value) {
        return;
    }
    todoToUpdate.value.dueDate = new Date(target.value);
}


/**
 * Adds a new assignee to the current Todo's assignee list#
 *
 * @param newAssignee assignee to be added
 */
function addAssignee(newAssignee: Assignee) {
    if (todoToUpdate.value && !todoToUpdate.value.assigneeList.some(assignee => assignee.id === newAssignee.id)) {
        todoToUpdate.value.assigneeList.push(newAssignee);
        showToast(new Toast("Success", "Assignee added.", "success", faCheck, 3));
    } else {
        showToast(new Toast("Error", "Assignee already exists.", "error", faXmark, 3));
    }
}

/**
 * Validates the input fields of the current Todo
 *
 * @returns {boolean} `true` if all input fields are valid, otherwise `false`
 */
function inputValidation() : boolean{
    if (!todoToUpdate.value) {
        return false;
    }

    const hasValidTitle = todoToUpdate.value.title.trim().length > 0;
    const hasValidDescription = todoToUpdate.value.description.trim().length > 0;
    const hasValidDueDate = !Number.isNaN(todoToUpdate.value.dueDate.getTime());

    todoTitleValidation.value = hasValidTitle;
    todoDescriptionValidation.value = hasValidDescription;
    todoDueDateValidation.value = hasValidDueDate;

    return hasValidTitle && hasValidDescription && hasValidDueDate;
}

/**
 * Handles the form submission for updating the current Todo
 */
function handleSubmit() {
    if (!inputValidation()) {
        showToast(new Toast("Error", "All required fields must be completed.", "error", faXmark, 5));
        return;
    }
    putTodo();
}

// Fetches the details of the current Todo and the list of available assignees
onMounted(() => {
    getTodo(currentTodoId.value)
    getAssignees()
})

</script>

<template>
    <div class="taskForm">
        <h1 class="formHeader">Todo Details: id {{ currentTodoId }}</h1>
        <form v-if="todoToUpdate" @submit.prevent="handleSubmit" class="taskFormContent">
            <div class="formField">
                <Input
                    id="title"
                    v-model="todoToUpdate.title"
                    label="Title"
                    placeholder="Enter a title for your task"
                    type="text"
                    :is-invalid="!todoTitleValidation"
                    class="inputStyled"
                />
            </div>

            <div class="formField">
                <Input
                    id="description"
                    v-model="todoToUpdate.description"
                    label="Description"
                    placeholder="Describe your task"
                    type="text"
                    :is-invalid="!todoDescriptionValidation"
                    class="inputStyled"
                />
            </div>

            <div class="formField">
                <Input
                    id="dueDate"
                    :model-value="todoToUpdate.dueDate ? convertToFormattedDateTime(todoToUpdate.dueDate) : ''"
                    @change="modifyDueDate"
                    label="DueDate"
                    type="datetime-local"
                    placeholder="Select a deadline"
                    :is-invalid="!todoDueDateValidation"
                    class="inputStyled"
                />
            </div>

            <div class="formField">
                <div class="checkbox-container">
                    <label>Status</label>
                    <div>
                        <input
                            type="checkbox"
                            :checked="todoToUpdate.finished"
                            @change="toggleFinishedStatus"
                        />
                        Finished
                    </div>
                </div>
            </div>

            <div class="assigneesContainer">
                <div class="availableTeam green-box">
                    <h2>Select Team Members</h2>
                    <div
                        v-for="assignee in availableAssignees"
                        :key="assignee.id"
                        class="teamMember"
                    >
                        <span>{{ assignee.prename }} {{ assignee.name }}</span>
                        <Button
                            @click="addAssignee(assignee)"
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
                        v-for="assignee in todoToUpdate.assigneeList"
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
                    mode="primary"
                    type="submit"
                >
                    <FontAwesomeIcon icon="check" class="iconSpacing" />
                    Save Changes
                </Button>
                <Button
                    class="cancelButton"
                    @click="redirectToTodos"
                    mode="secondary"
                    type="button"
                >
                    <FontAwesomeIcon icon="xmark" class="iconSpacing" />
                    Cancel
                </Button>
                <Button
                    class="deleteButton"
                    @click="deleteTodo"
                    mode="secondary"
                    type="button"
                >
                    <FontAwesomeIcon icon="trash" class="iconSpacing" />
                    Delete Todo
                </Button>
            </div>
        </form>

        <div v-else-if="currentPageState === PageState.LOADING" class="loading-state">
            <Spinner />
            <p>Loading Todo Details...</p>
        </div>

        <div v-else-if="currentPageState === PageState.ERROR" class="error-state">
            <p>Error loading the Todo. Please try again later.</p>
        </div>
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

.checkbox-container {
    display: flex;
    align-items: center;
    gap: 10px;
    color: #fff;
    font-weight: bold;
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

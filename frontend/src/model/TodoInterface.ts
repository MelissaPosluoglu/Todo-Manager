import type AssigneeInterface from "@/model/AssigneeInterface"

/**
 * Interface representing a Todo entity
 */
export default interface TodoInterface {

    // Unique identifier for the Todo item
    id: number;

    // Title of the Todo item
    title: string;

    // Description of the Todo item
    description: string;

    // Category of the Todo item
    category: string;

    // Indicates whether the Todo item is finished
    finished: boolean;

    // Date when the Todo item was created
    createdDate: Date;

    // Due date for the Todo item
    dueDate: Date;

    // Date when the Todo item was finished
    finishedDate: Date | null;

    // List of assignees associated with the Todo item
    assigneeList: Array<AssigneeInterface>;
}

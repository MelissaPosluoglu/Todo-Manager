/**
 * Interface representing an Assignee entity
 */
export default interface AssigneeInterface {

    // Unique identifier for the assignee
    id: number;

    // First name or given name of the assignee
    prename: string;

    // Last name or family name of the assignee
    name: string;

    // Email address of the assignee
    email: string;
}

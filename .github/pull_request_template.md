name: Pull Request
description: Create a pull request to contribute to the project
title: ""
labels: []
body:
  - type: markdown
    attributes:
      value: |
        Thanks for taking the time to contribute!
        
        Before submitting this PR, please make sure:
        - [ ] Your code builds locally without errors
        - [ ] You have run `./gradlew lint` and fixed any issues
        - [ ] You have added/updated tests as needed
        - [ ] You have updated documentation if needed
        
  - type: textarea
    id: description
    attributes:
      label: Description
      description: Please describe the changes in this PR and why they are needed.
    validations:
      required: true
  - type: input
    id: issue
    attributes:
      label: Related Issue
      description: Link to the related issue (if applicable)
      placeholder: "#123"
  - type: textarea
    id: testing
    attributes:
      label: Testing Done
      description: Describe the testing you have done
      placeholder: |
        - Tested on Android 14, Pixel 7
        - Ran ./gradlew test
        - Manual testing of feature X
  - type: textarea
    id: screenshots
    attributes:
      label: Screenshots
      description: Add screenshots if this PR includes UI changes
  - type: checkboxes
    id: checklist
    attributes:
      label: PR Checklist
      options:
        - label: I have tested these changes locally
        - label: I have added/updated tests as needed
        - label: I have run `./gradlew lint` without errors
        - label: My code follows the project's coding style
        - label: I have read AGENTS.md
          required: true

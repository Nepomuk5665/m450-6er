import React, {useEffect, useState} from 'react';
import './AddRecipe.css';
import {Form, Button, Col, Row, Alert} from 'react-bootstrap';
import {useNavigate, useParams} from "react-router-dom";

import axios from "axios";
import AddIngredient from "../AddIngredient/AddIngredient";

const baseURL = "http://localhost:8080/api/recipes";

// Formular zum Erstellen (/new-menues) und Bearbeiten (/edit/:id) eines Rezepts
function AddRecipe() {
    const navigate = useNavigate()
    const {id} = useParams()
    const [error, setError] = useState(null)
    const [formData, setFormData] = useState({
        name: '',
        description: '',
        imageUrl: '',
        ingredients: []
    })
    // listId: nur für React (key), wird nicht ans Backend geschickt
    const [listId, setListId] = useState(1)

    useEffect(() => {
        if (!id) return
        axios.get(`${baseURL}/recipe/${id}`)
            .then(({data}) => {
                if (!data) return setError("Rezept nicht gefunden.")
                const ingredients = (data.ingredients ?? []).map((ingredient, index) => ({...ingredient, listId: index + 1}))
                setFormData({
                    name: data.name ?? '',
                    description: data.description ?? '',
                    imageUrl: data.imageUrl ?? '',
                    ingredients: ingredients
                })
                setListId(ingredients.length + 1)
            })
            .catch(() => setError("Das Rezept konnte nicht geladen werden."))
    }, [id])

    const updateField = (event) => {
        setFormData({...formData, [event.target.name]: event.target.value})
    }

    const addIngredient = () => {
        setFormData({...formData, ingredients: [
                ...formData.ingredients, {listId: listId, name: '', unit: 'PIECE', amount: ''}
            ]})
        setListId(listId + 1)
    }

    const updateIngredient = (ingredientObj) => {
        const updatedIngredients = formData.ingredients.map((ingredient) =>
            ingredient.listId === ingredientObj.listId ? ingredientObj : ingredient)
        setFormData({...formData, ingredients: updatedIngredients})
    }

    const removeIngredient = (ingredientObj) => {
        const updatedIngredients = formData.ingredients.filter((ingredient) => ingredient.listId !== ingredientObj.listId)
        setFormData({...formData, ingredients: updatedIngredients})
    }

    const onSubmit = (event) => {
        event.preventDefault()
        const recipe = {
            name: formData.name.trim(),
            description: formData.description.trim(),
            imageUrl: formData.imageUrl.trim(),
            // id und comment mitschicken, damit bestehende Zutaten beim Bearbeiten erhalten bleiben
            ingredients: formData.ingredients.map(({id, name, comment, unit, amount}) =>
                ({id, name: name.trim(), comment, unit, amount: Number(amount)}))
        }
        const request = id ? axios.put(`${baseURL}/recipe/${id}`, recipe) : axios.post(baseURL, recipe)
        request
            .then(() => navigate("/"))
            .catch(() => setError("Das Rezept konnte nicht gespeichert werden."))
    }

    const renderIngredients = formData.ingredients.map(ingredient => <AddIngredient
        key={ingredient.listId}
        ingredient={ingredient}
        updateIngredient={updateIngredient}
        removeIngredient={removeIngredient}
    />)

    return (
        <div className="bg">
            <Form className="m-3" onSubmit={onSubmit}>
                <h1 className="h3 bg-dark text-bg-primary mt-2">{id ? "Edit Recipe" : "Add Recipe"}</h1>
                {error && <Alert variant="danger">{error}</Alert>}
                <Form.Group className="mb-1" controlId="formBasicName">
                    <Form.Label>Recipe Name:</Form.Label>
                    <Form.Control name="name" placeholder="Name" value={formData.name} onChange={updateField} required/>
                </Form.Group>
                <Form.Group className="mb-1" controlId="formBasicDescription">
                    <Form.Label>Description:</Form.Label>
                    <Form.Control name="description" placeholder="Description" value={formData.description} onChange={updateField}/>
                </Form.Group>
                <Form.Group className="mb-1 mb-5" controlId="formBasicImageUrl">
                    <Form.Label>Image URL:</Form.Label>
                    <Form.Control name="imageUrl" type="url" placeholder="URL" value={formData.imageUrl} onChange={updateField}/>
                </Form.Group>
                <Row>
                    <Col>Ingredient</Col>
                    <Col>Unit</Col>
                    <Col>Quantity</Col>
                    <Col xs={1}></Col>
                </Row>
                <hr/>
                {renderIngredients}
                <Row>
                    <Button variant='warning' onClick={addIngredient} className="mt-1">Add Ingredient</Button>
                </Row>
                <Button variant="primary" type="submit" className="mt-3 mb-5">
                    Submit
                </Button>
            </Form>
        </div>
    )
}

export default AddRecipe;

//This only works if package.json has "type": "module"
import express from 'express'; 

// Create the app:
// express() is a factory function — 
// calling it returns a fresh application object. 
// app is what you'll attach routes and config to.
const app = express();

// Define the route and port:
const PORT = 3001;
// app.get(path, handler) registers a handler for GET requests to that path. 
// The handler always receives (req, res) — 
// req has the incoming request data, 
// res is what you use to reply. res.send(...) 
// writes the response body and ends the request.
app.get('/', (req, res) => {
  res.send('Hello from the webhook service');
});

// Start listening:
// app.listen binds the server to a port and keeps the process alive. 
// The callback just fires once it's actually up — 
// useful for confirming in your terminal that it started.
app.listen(PORT, () => {
  console.log(`Webhook service listening on port ${PORT}`);
});
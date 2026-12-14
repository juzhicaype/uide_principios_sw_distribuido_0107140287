package registry;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Collection;
import java.util.stream.Collectors;

import net.Network;
import utils.Maybe;
import registry.requests.GetServices;
import registry.responses.Response;
import registry.responses.ServicesList;

public class Registry {

    private HashMap<String, Network> networks;
    private HashMap<Connection, ArrayList<String>> _registered;

    public Registry() {
        networks = new HashMap<>();
        _registered = new HashMap<>();
    }

    public void AddNetwork(String protocol, Network network) {
        networks.put(protocol, network);
    }

    public synchronized Maybe<ArrayList<String>> register(
            Connection connection) throws IOException {

        if (!networks.containsKey(connection.protocol)) {
            return Maybe.none();
        }

        Network network = networks.get(connection.protocol);

        Maybe<Response> response = network.send(
            connection.uri,
            connection.discoveryPort,
            new GetServices()
        );

        if (!response.hasValue()
                || response.value().type != Response.Types.ServicesList) {
            return Maybe.none();
        }

        ServicesList services = (ServicesList) response.value();

        ArrayList<String> registeredServices;

        if (_registered.containsKey(connection)) {
            registeredServices = _registered.get(connection);
            _registered.remove(connection);
            _registered.put(connection, registeredServices);
        } else {
            registeredServices = new ArrayList<>();
            _registered.put(connection, registeredServices);
        }

        ArrayList<String> newServices = new ArrayList<>();

        for (String service : services.services) {

            if (!registeredServices.contains(service)) {
                newServices.add(service);
                registeredServices.add(service);
            }
        }

        return Maybe.some(newServices);
    }

    public synchronized void checkAlive() {

        Iterator<Connection> iterator =
            _registered.keySet().iterator();

        while (iterator.hasNext()) {

            Connection connection = iterator.next();

            Network network = networks.get(connection.protocol);

            Maybe<Response> response = network.send(
                connection.uri,
                connection.discoveryPort,
                new GetServices()
            );

            if (!response.hasValue()) {

                iterator.remove();

                System.out.println(
                    "[Registry] Nodo inactivo eliminado: "
                    + connection.name + " "
                    + connection.uri + ":" + connection.port
                );
            }
        }
    }

    public synchronized Maybe<ArrayList<Connection>> get(
            String serviceName) {

        checkAlive();

        ArrayList<Connection> connections =
            new ArrayList<>(
                _registered.entrySet()
                    .stream()
                    .filter(entry ->
                        entry.getValue().contains(serviceName))
                    .map(entry -> entry.getKey())
                    .collect(Collectors.toList())
            );

        if (!connections.isEmpty()) {
            return Maybe.some(connections);
        }

        return Maybe.none();
    }

    public synchronized Maybe<ArrayList<String>> getServices() {

        checkAlive();

        ArrayList<String> services =
            new ArrayList<>(
                _registered.values()
                    .stream()
                    .flatMap(Collection::stream)
                    .collect(Collectors.toList())
            );

        if (!services.isEmpty()) {
            return Maybe.some(services);
        }

        return Maybe.none();
    }
}
package io.github.kings1990.plugin.fastrequest.view.component.tree;

import io.github.kings1990.plugin.fastrequest.model.ApiService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.swing.tree.DefaultMutableTreeNode;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NodeUtilTest {
    @ParameterizedTest
    @ValueSource(strings = {"GET", "POST", "PUT", "DELETE"})
    void recognizesHttpMethodsWithoutMethodLevelPath(String verb) {
        assertTrue(NodeUtil.hasJaxRsMapping(("javax.ws.rs." + verb)::equals));
    }

    @Test
    void keepsPathMappingsAndSkipsUnrelatedMethods() {
        assertTrue(NodeUtil.hasJaxRsMapping("javax.ws.rs.Path"::equals));
        assertFalse(NodeUtil.hasJaxRsMapping(Set.of("other.GET", "javax.ws.rs.Produces")::contains));
        assertFalse(NodeUtil.hasJaxRsMapping(name -> false));
    }

    @Test
    void compactingPackagesKeepsClassesAlongsideASingleSubpackage() {
        ApiService parent = service("demo.api", "Users", "/users");
        ApiService child = service("demo.api.admin", "Roles", "/roles");
        DefaultMutableTreeNode root = new DefaultMutableTreeNode();

        NodeUtil.convertToRoot(root, NodeUtil.convertToMap(List.of(parent, child)), List.of("GET"));

        assertEquals(2, root.getLeafCount());
        assertEquals("demo.api", root.getChildAt(0).getChildAt(0).toString());
        assertEquals("/roles", root.getFirstLeaf().toString());
        assertEquals("/users", root.getLastLeaf().toString());
    }

    private ApiService service(String packageName, String className, String path) {
        ApiService.ApiMethod method = new ApiService.ApiMethod(null, path, "", "list", "GET");
        return new ApiService("app", packageName, className, List.of(method));
    }
}

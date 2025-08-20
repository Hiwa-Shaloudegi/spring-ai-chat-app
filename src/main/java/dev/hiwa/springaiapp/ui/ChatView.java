package dev.hiwa.springaiapp.ui;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.Route;
import org.springframework.ai.chat.client.ChatClient;


@Route("")
public class ChatView extends VerticalLayout {

    private final ChatClient chatClient;


    private VerticalLayout chatContainer;
    private TextArea messageInput;
    private Button sendButton;

    public ChatView(ChatClient.Builder builder) {
        this.chatClient = builder.build();


        setupLayout();
        createHeader();
        createChatArea();
        createInputArea();

        getElement()
                .getStyle()
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                .set("min-height", "100vh")
                .set("padding", "20px");
    }


    private void setupLayout() {
        setSpacing(false);
        setPadding(false);
        setMargin(false);
        setSizeFull();
        setJustifyContentMode(JustifyContentMode.CENTER);
        setAlignItems(Alignment.CENTER);
    }

    private void createHeader() {
        H1 title = new H1("ChatGPT Clone");
        title
                .getStyle()
                .set("color", "white")
                .set("text-align", "center")
                .set("font-weight", "300")
                .set("margin", "0 0 20px 0")
                .set("font-size", "2.5em");

        add(title);
    }

    private void createChatArea() {
        Div chatWrapper = new Div();
        chatWrapper.setWidth("800px");
        chatWrapper.setHeight("600px");
        chatWrapper
                .getStyle()
                .set("background", "white")
                .set("border-radius", "20px")
                .set("box-shadow", "0 20px 40px rgba(0,0,0,0.1)")
                .set("overflow", "hidden")
                .set("display", "flex")
                .set("flex-direction", "column");

        chatContainer = new VerticalLayout();
        chatContainer.setSpacing(true);
        chatContainer.setPadding(true);
        chatContainer
                .getStyle()
                .set("flex", "1")
                .set("overflow-y", "auto")
                .set("padding", "30px")
                .set("background", "#fafafa");

        chatWrapper.add(chatContainer);
        add(chatWrapper);
    }

    private void createInputArea() {
        HorizontalLayout inputLayout = new HorizontalLayout();
        inputLayout.setWidth("800px");
        inputLayout.setSpacing(false);
        inputLayout.setPadding(false);
        inputLayout
                .getStyle()
                .set("background", "white")
                .set("border-radius", "25px")
                .set("margin-top", "20px")
                .set("box-shadow", "0 10px 30px rgba(0,0,0,0.1)")
                .set("padding", "10px 20px")
                .set("align-items", "center");

        messageInput = new TextArea();
        messageInput.setPlaceholder("Type your message here...");
        messageInput
                .getStyle()
                .set("border", "none")
                .set("outline", "none")
                .set("resize", "none")
                .set("font-size", "16px")
                .set("flex", "1")
                .set("max-height", "120px")
                .set("background", "transparent");
        messageInput.setMinHeight("50px");
        messageInput.setMaxHeight("120px");

        sendButton = new Button(VaadinIcon.PAPERPLANE.create());
        sendButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        sendButton
                .getStyle()
                .set("border-radius", "50%")
                .set("width", "50px")
                .set("height", "50px")
                .set("margin-left", "10px")
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                .set("border", "none")
                .set("cursor", "pointer")
                .set("transition", "transform 0.2s ease");

        sendButton
                .getElement()
                .addEventListener("mouseenter",
                                  e -> sendButton.getStyle().set("transform", "scale(1.1)")
                );
        sendButton
                .getElement()
                .addEventListener("mouseleave", e -> sendButton.getStyle().set("transform", "scale(1)"));

        sendButton.addClickListener(e -> sendMessage());

        messageInput.addKeyPressListener(Key.ENTER, e -> {

        });

        inputLayout.add(messageInput, sendButton);
        inputLayout.setFlexGrow(1, messageInput);

        add(inputLayout);
    }

    private void sendMessage() {
        String message = messageInput.getValue().trim();
        if (message.isEmpty()) return;

        addUserMessage(message);
        messageInput.clear();
        messageInput.focus();

        UI ui = UI.getCurrent();
        ui.access(() -> {
            addAIMessage(chatClient.prompt(message).call().content());
        });
    }

    private void addUserMessage(String message) {
        addMessage(message, true);
    }

    private void addAIMessage(String message) {
        addMessage(message, false);
    }

    private void addMessage(String message, boolean isUser) {
        HorizontalLayout messageLayout = new HorizontalLayout();
        messageLayout.setSpacing(false);
        messageLayout.setPadding(false);
        messageLayout.setWidthFull();

        Div messageBubble = new Div();
        Span messageText = new Span(message);
        messageText
                .getStyle()
                .set("word-wrap", "break-word")
                .set("line-height", "1.4")
                .set("font-size", "15px");

        messageBubble.add(messageText);
        messageBubble
                .getStyle()
                .set("max-width", "70%")
                .set("padding", "15px 20px")
                .set("border-radius", "20px")
                .set("margin", "5px 0")
                .set("box-shadow", "0 2px 10px rgba(0,0,0,0.1)")
                .set("position", "relative");

        if (isUser) {
            messageBubble
                    .getStyle()
                    .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                    .set("color", "white")
                    .set("margin-left", "auto")
                    .set("border-bottom-right-radius", "5px");
            messageLayout.setJustifyContentMode(JustifyContentMode.END);
        }
        else {
            messageBubble
                    .getStyle()
                    .set("background", "white")
                    .set("color", "#333")
                    .set("border", "1px solid #e0e0e0")
                    .set("border-bottom-left-radius", "5px");
            messageLayout.setJustifyContentMode(JustifyContentMode.START);
        }

        messageLayout.add(messageBubble);
        chatContainer.add(messageLayout);

        // Auto-scroll to bottom
        getUI().ifPresent(ui -> ui
                .getPage()
                .executeJs("arguments[0].scrollTop = arguments[0].scrollHeight;",
                           chatContainer.getElement()
                ));
    }


}
